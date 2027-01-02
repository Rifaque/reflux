package dev.reflux.ui.state

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.SemanticAction
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaId
import dev.reflux.core.model.MediaItem
import dev.reflux.core.model.ProfileId
import dev.reflux.core.model.SourceId
import dev.reflux.core.playback.AutoplayPolicy
import dev.reflux.core.playback.MasterVolume
import dev.reflux.core.playback.SystemVolume
import dev.reflux.core.model.VersionId
import dev.reflux.core.playback.AudioChoice
import dev.reflux.core.playback.AudioPreference
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.applyTo
import dev.reflux.core.playback.ChapterSteps
import dev.reflux.core.playback.DynamicRange
import dev.reflux.core.playback.PictureAbilities
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PictureAspect
import dev.reflux.core.playback.SubtitleDelay
import dev.reflux.core.playback.CapabilityFacts
import dev.reflux.core.playback.DeliveryMode
import dev.reflux.core.playback.PassthroughPolicy
import dev.reflux.core.playback.PlanPart
import dev.reflux.core.playback.PlanReason
import dev.reflux.core.playback.PlaybackComparison
import dev.reflux.core.playback.PlaybackReport
import dev.reflux.core.playback.PlaybackController
import dev.reflux.core.playback.PlaybackEvidence
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.SubtitleChoice
import dev.reflux.core.playback.SubtitleColor
import dev.reflux.core.playback.SubtitleKind
import dev.reflux.core.playback.SubtitleOutline
import dev.reflux.core.playback.SubtitlePreference
import dev.reflux.core.playback.SubtitleStyle
import dev.reflux.core.playback.TrackType
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.Player
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.SeekHold
import dev.reflux.core.playback.SkipSegment
import dev.reflux.core.playback.SkipSegments
import dev.reflux.core.playback.WatchReporter
import dev.reflux.core.source.NegotiatingSource
import dev.reflux.core.source.PlaybackEvidenceSource
import dev.reflux.core.source.SourceLocality
import dev.reflux.core.source.SourceCapability
import dev.reflux.library.Library
import dev.reflux.library.LibraryEntry
import dev.reflux.library.PlaybackPlan
import dev.reflux.library.SyncingWatchReporter
import dev.reflux.library.activeProfile
import dev.reflux.library.planPlayback
import dev.reflux.library.rememberSubtitle
import dev.reflux.library.profileSetting
import dev.reflux.library.setProfileSetting
import dev.reflux.library.LibraryScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.plus
import kotlinx.coroutines.withContext
import kotlin.math.abs

/** The post-play prompt: a countdown into [entry], or a "still watching?" question when [asks] is set. */
/**
 * The volume the player shows: [level] from 0 to 100 and whether it is [muted], and whether it is the [system]'s master volume
 * (the desktop's, D-58) or, where that cannot be reached, Reflux's own.
 */
data class VolumeReading(val level: Int, val muted: Boolean, val system: Boolean) {
    /** What a bar and a number show: nothing while muted. */
    val shown: Int get() = if (muted) 0 else level
}

data class UpNext(val entry: LibraryEntry, val totalMs: Long, val remainingMs: Long, val asks: Boolean, /** It asks because the viewer turned off going on by itself. */ val offered: Boolean = false) {
    /** What is asked, in a few words; null while it goes on by itself. */
    val question: String? get() = if (!asks) null else if (offered) "Up next" else "Still watching?"
}

/**
 * The player's lists, one level below the transport controls (docs/product/PLAYBACK.md, "The player's lists"). [EPISODES]
 * browses the show's seasons, the one playing marked. [ADVANCED] is the last list, and the one way to [INFO], the playback
 * report, which is never an ordinary list of its own (RC 1 Part 2, B).
 */
enum class PlayerMenu(val title: String) {
    EPISODES("Episodes"), CHAPTERS("Chapters"), AUDIO("Audio"), SUBTITLES("Subtitles"), SPEED("Speed"),

    /** Louder, quieter and mute, for what is operated by moving focus: a remote or a controller, which have no speaker in the bar (PLAY-21). */
    VOLUME("Volume"), ADVANCED("Advanced"),

    /** The playback report, reached from [ADVANCED]: not a tab, and not what any button opens. */
    INFO("Playback details"),

    /** How subtitles look (RC 1 Part 2, J), reached from the last line of [SUBTITLES]: not a tab of its own. */
    SUBTITLE_STYLE("Subtitle appearance"),

    /** Aspect, zoom, deinterlacing and colour (PLAY-09), reached from [ADVANCED]. */
    PICTURE("Picture"),

    /** The picture track of a file that has more than one (PLAY-12), reached from [ADVANCED]. */
    VIDEO_TRACK("Video track"),

    /** How early or late subtitles show, for this title (SUB-03), reached from [ADVANCED]. */
    SUBTITLE_DELAY("Subtitle timing"),
    ;

    /** The list this one is reached from, and goes back to: null for a list that is a tab. */
    val parent: PlayerMenu? get() = when (this) {
        INFO, PICTURE, VIDEO_TRACK, SUBTITLE_DELAY -> ADVANCED
        SUBTITLE_STYLE -> SUBTITLES
        else -> null
    }

    /** Whether its lines are settings stepped with left and right ([PlaybackSession.adjust]). */
    val adjusting: Boolean get() = this == SUBTITLE_STYLE || this == PICTURE || this == SUBTITLE_DELAY
}

/**
 * The right stick's scene navigation while it is under way (B-029): where playback was when it began ([originMs]) and
 * the scene chosen now ([targetMs]). Playback is not moved until it is committed; cancelling leaves it where it is.
 */
data class SceneScrub(val originMs: Long, val targetMs: Long)

/**
 * What the seek keys have just moved the position by, all told ([amountMs], back is negative), while it is shown at its place on the
 * timeline (PLAY-23). Quick jumps the same way add up; [serial] says that another came.
 */
data class SeekJump(val amountMs: Long, val forward: Boolean, val serial: Int)

/**
 * One line of a [PlayerMenu]. [selected] marks what is in effect now; [opens] marks a line that leads to another list; [adjusts]
 * marks a setting whose value ([detail]) steps with left and right ([PlaybackSession.adjust]); [inert] a line that only says something.
 */
data class MenuOption(
    val label: String,
    val detail: String? = null,
    val selected: Boolean = false,
    val opens: Boolean = false,
    val adjusts: Boolean = false,
    val inert: Boolean = false,
)

/**
 * One visit to the player: the work being played, its neighbours, and what happens when it ends.
 *
 * The player UI renders [state] and forwards semantic actions to [handle]; engine-independent playback
 * behavior (default tracks, watch reporting, skipping) stays in the core `PlaybackController`.
 */
@Stable
class PlaybackSession internal constructor(
    private val app: AppState,
    private val player: Player,
    /**
     * Where playback was started from: the unified library, or a source's own page, whose playback and next
     * episodes stay on that source (docs/product/NAVIGATION.md, section 8).
     */
    internal val libraryScope: LibraryScope = LibraryScope.Unified,
) {
    private val scope: CoroutineScope = app.scope + SupervisorJob(app.scope.coroutineContext[Job])
    private val autoplay = AutoplayPolicy()
    private val wasFullscreen = app.platform.fullscreen

    /** Whether the player was stepped aside from a desktop window's fullscreen by a command, to be given back on [expand]. */
    private var minimisedFromFullscreen = false
    private var controller: PlaybackController? = null
    private var reporter: SerialWatchReporter? = null
    private var sourceId: SourceId? = null
    private var itemId: MediaId? = null
    private var countdown: Job? = null
    private var waiting: Job? = null
    private var waitedTooLong = false
    private var begun = false
    private var endHandled = false
    private var silence: Job? = null
    private var evidenceAsked = false
    private var evidenceJob: Job? = null
    private var current: PlaybackPlan? = null

    /** A failure has already been planned around once for this work: once is all it gets. */
    private var replanned = false

    /** The engine's refusal of this load's starting place has been dealt with. */
    private var placeChecked = false

    /** The audio track last asked for by position, which is the viewer's if they chose one in the player. */
    private var chosenAudio: Int? = null
    private var closing: Job? = null
    private val closed: Boolean get() = closing != null

    /**
     * Whose this playback is: the profile that was watching when it began. Everything the session keeps for a viewer (its
     * reports, the subtitle choice it remembers) is theirs, whoever is watching later; a profile switch ends the session
     * first (docs/product/WATCH_STATE.md, "Profiles").
     */
    val owner: ProfileId = app.library.activeProfile()

    val state: StateFlow<PlayerState> get() = player.state

    var entry: LibraryEntry? by mutableStateOf(null)
        private set

    /** The headline shown in the player: the movie or show title. */
    var title by mutableStateOf("")
        private set

    /** The line under it: `S1 · E2 · Cat's in the Bag...` or the year. */
    var subtitle: String? by mutableStateOf(null)
        private set

    var previous: LibraryEntry? by mutableStateOf(null)
        private set

    var next: LibraryEntry? by mutableStateOf(null)
        private set

    /** The show's seasons and their episodes, in the scope it plays in, for the episode browser; empty for a film. */
    private var seasons: List<EpisodeSeason> by mutableStateOf(emptyList())

    /** The season the episode browser shows, by its place in [seasons]. */
    var browsedSeason by mutableIntStateOf(0)
        private set

    /** Whether the episode browser lists the seasons, to change which one it shows. */
    var choosingSeason by mutableStateOf(false)
        private set

    var upNext: UpNext? by mutableStateOf(null)
        private set

    /** Set when playback failed; the player explains it and offers the way back. */
    var error: PlaybackError? by mutableStateOf(null)
        private set

    /** The open menu, if any. While one is open, navigation and select act on it instead of on playback. */
    var menu: PlayerMenu? by mutableStateOf(null)
        private set

    /** The option of [menu] that Select would choose; moved by navigation, so menus work without a pointer. */
    var highlighted by mutableIntStateOf(0)
        private set

    /** Playing with no sound because no audio track could be used. Said once, and the picture goes on. */
    var silent by mutableStateOf(false)
        private set

    /** What the source says happened to this playback, once it has been asked. For diagnostics and tests. */
    var evidence: PlaybackEvidence? by mutableStateOf(null)
        private set

    /** What was planned beside what happened, once the source has been asked. For diagnostics and tests. */
    var comparison: PlaybackComparison? by mutableStateOf(null)
        private set

    /** Advances on every user interaction, so the player UI can reveal its controls. */
    var interactions by mutableIntStateOf(0)
        private set

    /**
     * How this session is shown now. It is the same session either way: nothing about what plays, what was planned,
     * what is reported, or whose it is changes with it.
     */
    var presentation by mutableStateOf(PlayerPresentation.FULL)
        private set

    /**
     * Whether the picture is moving and nothing needs the viewer: playing or waiting for data, with no failure and no
     * question. What Back at the root takes into the system's window rather than leaving paused.
     */
    internal fun runningInDock(): Boolean =
        !closed && error == null && upNext == null && player.state.value.status.let { it == PlayerStatus.PLAYING || it == PlayerStatus.BUFFERING }

    /** The source what is playing comes from, for whoever is about to take that source away. */
    internal val playingFrom: SourceId? get() = sourceId

    /**
     * Steps aside into the mini-player, where the device has one, so the viewer can browse while this plays. A
     * failure is not put aside: it is read and answered where it is.
     *
     * @return whether the session is in the mini-player now.
     */
    fun collapse(): Boolean {
        if (closed || !app.miniPlayerAvailable || error != null || presentation == PlayerPresentation.SYSTEM) return false
        if (presentation == PlayerPresentation.MINI) return true
        menu = null
        volumePanelOpen = false
        cancelSeekHold()
        endBoost()
        // The window goes back to how it was before the player took it: browsing is not done across a whole screen
        // the viewer did not ask for.
        minimisedFromFullscreen = inWindowFullscreen
        if (app.platform.fullscreen != wasFullscreen) app.platform.requestFullscreen(wasFullscreen)
        presentation = PlayerPresentation.MINI
        return true
    }

    /** Comes back from the mini-player to the full player. */
    fun expand() {
        if (closed || presentation != PlayerPresentation.MINI) return
        presentation = PlayerPresentation.FULL
        // The player comes back as it was stepped aside from: from fullscreen, to fullscreen; from the window, to the window.
        if (minimisedFromFullscreen && inWindowFullscreen.not()) app.platform.requestFullscreen(true)
        minimisedFromFullscreen = false
        touch()
    }

    /** A desktop window is fullscreen (Android's landscape lock also sets the flag, but is not a layer of its own). */
    private val inWindowFullscreen: Boolean
        get() = app.platform.fullscreenMode == FullscreenMode.WINDOW && app.platform.fullscreen

    /**
     * The system's window has taken the picture (Android's picture-in-picture), confirmed by the platform. The same
     * session, the same engine: nothing is loaded and nothing is planned. Refused where the platform has no such window.
     */
    fun enterSystem(): Boolean {
        if (closed || !app.systemPresentationAvailable) return false
        if (presentation == PlayerPresentation.SYSTEM) return true
        menu = null
        cancelSeekHold()
        endBoost()
        presentation = PlayerPresentation.SYSTEM
        return true
    }

    /**
     * The system's window is gone. [expanded]: the viewer brought the app back, so the full player has the screen, whatever
     * presentation it came from; otherwise they closed the window, which is ending playback: its place is recorded and its
     * stream released, as Stop does.
     */
    fun leaveSystem(expanded: Boolean) {
        if (closed || presentation != PlayerPresentation.SYSTEM) return
        if (expanded) {
            presentation = PlayerPresentation.FULL
            touch()
        } else {
            close()
        }
    }

    /** The system's master volume as last read, while it can be reached; null while it cannot, or where there is none. */
    private var master: MasterVolume? by mutableStateOf(null)

    /** Advances on each change of the volume, whoever made it, so the player can show it where the controls are not. */
    var volumeNudge by mutableIntStateOf(0)
        private set

    /** Advances on each step and mute made here, and not by the device's own keys, which have a sign of the system's (B-316). */
    var volumeStepsHere by mutableIntStateOf(0)
        private set

    /** The level beside the speaker is kept open: pressed by a finger, which has no hover to open it (PLAY-19). */
    var volumePanelOpen by mutableStateOf(false)
        private set

    init {
        val port = app.platform.masterVolume
        master = port?.volume?.value
        if (master != null) {
            // The system's volume is the volume; the engine stays at full so that nothing is attenuated twice.
            player.setVolume(100)
            player.setMuted(false)
        } else {
            player.setVolume(app.volume)
            player.setMuted(app.muted)
        }
        if (port != null) {
            scope.launch { port.volume.collect(::onMasterReading) }
            // A change made elsewhere is shown here; it is never written back.
            scope.launch { port.outsideChanges.collect { volumeNudge++ } }
        }
        applyOutputChoices()
        scope.launch { player.state.collect(::onState) }
    }

    // Outputs (PLAY-01, PLAY-03) ---------------------------------------------------------------------

    /** Gives the engine the viewer's passthrough formats (none at a speed other than normal) and HDR choice. */
    private fun applyOutputChoices() {
        if (app.platform.offersPassthroughChoice) player.setAudioPassthrough(PassthroughPolicy.effective(app.passthroughFormats, speedNow))
        if (app.platform.offersHdrChoice) player.setHdrOutput(app.hdrOutput)
    }

    private var speedNow = 1.0
    private var refusedSaid = false

    /** What is said while the speed has taken passthrough away; null otherwise (AC-PLAY-02-3). */
    val speedNotice: String? get() = if (app.platform.offersPassthroughChoice) PassthroughPolicy.speedNotice(app.passthroughFormats, speedNow) else null

    /** Once per playback: formats were asked for the track playing and the output did not take it compressed (AC-PLAY-01-2). */
    private fun watchPassthrough(state: PlayerState) {
        if (refusedSaid || !app.platform.offersPassthroughChoice) return
        val codec = state.audioTracks.firstOrNull { it.id == state.selectedAudioId }?.codec
        if (!PassthroughPolicy.refused(app.passthroughFormats, speedNow, codec, state.output)) return
        refusedSaid = true
        app.notify(Problems.PASSTHROUGH_REFUSED)
    }

    // Volume ---------------------------------------------------------------------------------------

    /**
     * What the volume is, and whose: the system's master volume where Reflux can reach it, otherwise the engine's own, which
     * the viewer is told is Reflux's alone (D-58).
     */
    fun volumeReading(state: PlayerState = player.state.value): VolumeReading =
        master?.let { VolumeReading(it.level, it.muted, system = true) } ?: VolumeReading(state.volume, state.muted, system = false)

    /** The system's own volume can be read and set from here: what a finger on the picture and the Volume list need, and are not offered without (AC-PLAY-21-2). */
    val reachesSystemVolume: Boolean get() = master != null

    private fun reachablePort(): SystemVolume? = app.platform.masterVolume?.takeIf { it.volume.value != null }

    private fun onMasterReading(reading: MasterVolume?) {
        val was = master
        master = reading
        if (reading != null) {
            val engine = player.state.value
            if (engine.volume != 100) player.setVolume(100)
            if (engine.muted) player.setMuted(false)
        } else if (was != null) {
            // The system's volume went out of reach: Reflux's own, as it was before, until it comes back.
            player.setVolume(app.volume)
            player.setMuted(app.muted)
        }
    }

    /** The speaker is pressed: with its level in sight ([showing]) it mutes; otherwise it opens the level, for a finger. */
    fun pressSpeaker(showing: Boolean) {
        if (!showing) return toggleVolumePanel()
        touch()
        toggleMute()
    }

    /** Opens the level beside the speaker, or puts it away. */
    fun toggleVolumePanel() {
        touch()
        menu = null
        volumePanelOpen = !volumePanelOpen
    }

    fun closeVolumePanel() {
        volumePanelOpen = false
    }

    /** One step of the volume (and the mute) wherever it lives; false for any other action. */
    private fun volumeAction(action: SemanticAction): Boolean {
        when (action) {
            SemanticAction.VOLUME_UP -> stepVolume(VOLUME_STEP)
            SemanticAction.VOLUME_DOWN -> stepVolume(-VOLUME_STEP)
            SemanticAction.MUTE -> toggleMute()
            else -> return false
        }
        return true
    }

    private fun stepVolume(delta: Int) {
        val port = reachablePort()
        if (port == null) {
            player.setVolume((player.state.value.volume + delta).coerceIn(0, 100))
        } else {
            val now = port.volume.value ?: return
            port.setLevel((now.level + delta).coerceIn(0, 100))
            if (delta > 0 && now.muted) port.setMuted(false)
        }
        volumeNudge++
        volumeStepsHere++
    }

    /**
     * Moves the volume by [delta] percent: the wheel over the volume button, which turns it by a few percent a notch rather than
     * the keys' five. Counts as still watching and, like the keys, brings nothing up.
     */
    fun adjustVolume(delta: Int) {
        if (delta == 0) return
        stillWatching()
        stepVolume(delta)
    }

    /** The volume as a finger drags it over the picture (PLAY-20): the controls are not brought up. */
    fun dragVolume(level: Int) {
        val now = volumeReading()
        if (level.coerceIn(0, 100) == now.shown) return
        stillWatching()
        writeVolume(level)
    }

    /** Mutes, or unmutes, the volume. */
    fun toggleMute() {
        stillWatching()
        val port = reachablePort()
        if (port == null) controller?.handle(SemanticAction.MUTE) else port.volume.value?.let { port.setMuted(!it.muted) }
        volumeNudge++
        volumeStepsHere++
    }

    internal suspend fun load(plan: PlaybackPlan) {
        val itemId = plan.itemId
        val details = app.read {
            val entry = entry(itemId)
            Details(
                entry,
                entry?.item?.let { heading(it) } ?: (plan.request.title to null),
                entry?.item?.let { neighbours(it, libraryScope) } ?: (null to null),
                entry?.item?.let { episodeSeasons(it, libraryScope) }.orEmpty(),
            )
        }
        controller?.stop()
        countdown?.cancel()
        upNext = null
        error = null
        menu = null
        endHandled = false
        begun = false
        waitedTooLong = false
        waiting?.cancel()
        waiting = null
        silence?.cancel()
        silence = null
        silent = false
        evidence = null
        comparison = null
        evidenceAsked = false
        // What it would find now is this load's stream, and it would hold that against the last load's plan.
        evidenceJob?.cancel()
        evidenceJob = null
        placeChecked = false
        if (this.itemId != itemId) {
            replanned = false
            chosenAudio = null
            // What was for the last title is not for this one: its speed, its subtitle delay, the file's picture controls.
            startTitleAfresh()
        }
        endScrub()
        if (current?.version?.version?.location != plan.version.version.location || previews == null) startPreviews(plan)
        current = plan
        this.itemId = itemId
        entry = details.entry
        title = details.heading.first
        subtitle = details.heading.second
        previous = details.neighbours.first
        next = details.neighbours.second
        seasons = details.seasons
        sourceId = plan.version.version.location.sourceId
        val reporter = SerialWatchReporter(
            SyncingWatchReporter(app.library, plan.version.version, plan.source, app.scope + app.background, profile = owner),
            app.scope,
            app.background,
        )
        this.reporter = reporter
        // The language the viewer chose for this work's sound carries into this title, where the file has it (PLAY-11).
        audioPreference = app.read { AudioPreference.decode(profileSetting(AudioPreference.key(audioWork(details.entry?.item, itemId).value))) }
        controller = PlaybackController(
            player = player,
            itemId = itemId,
            reporter = reporter,
            preferences = app.viewer.withAudio(audioPreference),
            onSkip = { forward -> switchTo(if (forward) next else previous) },
            onSeekRefused = ::seekRefused,
        ).also { it.start(scope, withKeptAudio(plan)) }
        // A new load of the same title (another track, another version) keeps what the viewer set; the engine started afresh.
        if (subtitleDelayTenths != 0) player.setSubtitleDelay(SubtitleDelay.seconds(subtitleDelayTenths))
        // The engine may already say what it said for the last load; the wait for this one starts now.
        watchWaiting(player.state.value.status)
        Problems.handoff(plan.resume)?.let(app::notify)
    }

    /**
     * The viewer's patience, measured on the player's states and nothing else: [PATIENCE_MS] of continuous
     * waiting (loading, or playback that wants to run and has no data) becomes a stated failure, once. An
     * engine that cannot start, or a source that stops sending without closing its connection, reports
     * nothing at all, so the silence itself is the failure. Playing from what is buffered is not waiting,
     * time paused is not waiting, and a wait that ends restarts the count. If playback goes on after all,
     * the message makes way for it.
     */
    private fun watchWaiting(status: PlayerStatus) {
        if (status !in WAITING) {
            waiting?.cancel()
            waiting = null
        } else if (waiting == null && error == null) {
            waiting = scope.launch {
                delay(PATIENCE_MS)
                giveUpWaiting()
            }
        }
    }

    private var subtitlesLost = 0

    private fun giveUpWaiting() {
        if (error != null || player.state.value.status !in WAITING) return
        waitedTooLong = true
        error = PlaybackError(if (begun) Problems.SOURCE_STOPPED else Problems.PLAYBACK_STALLED, null, canRetry = true)
        menu = null
        app.platform.report(
            if (begun) "Playback of \"$title\" waited ${PATIENCE_MS / 1000} s for data" else "Playback of \"$title\" did not start within ${PATIENCE_MS / 1000} s",
        )
        // The playback failed; whether the source is there is for a check of the source to say. Only a check:
        // reading the source again would end the playback's session on a media server while it waits.
        sourceId?.let(app::checkAvailability)
    }

    /**
     * A playback with sound and no track in use is not normal playback, though the engine calls it playing. It
     * has to last [SILENCE_MS]: an engine settles on its tracks a moment after it starts. There is no conversion to
     * fall back on, so the picture goes on and the viewer is told once (docs/product/PLAYBACK.md).
     */
    private fun watchSilence(state: PlayerState) {
        if (!state.audioUnavailable) {
            silence?.cancel()
            silence = null
        } else if (silence == null && !silent) {
            silence = scope.launch {
                delay(SILENCE_MS)
                val now = player.state.value
                if (!now.audioUnavailable) return@launch
                // An attempt has shown this audio does not play here: the source may still convert it.
                if (planAround(PlanPart.AUDIO)) return@launch
                silent = true
                app.notify(Problems.NO_SOUND)
                val codecs = (now.audioTracks.map { it.codec ?: "unknown" } + now.unsupportedAudioCodecs).distinct().joinToString(" ")
                app.platform.report("Playback of \"$title\" has audio ($codecs) and none of it is playing")
            }
        }
    }

    /** A subtitle a server was making and never delivered is a thing the viewer chose and is not getting. */
    private fun watchSubtitles(state: PlayerState) {
        val lost = state.subtitlesNotLoaded > subtitlesLost
        subtitlesLost = state.subtitlesNotLoaded
        if (!lost) return
        app.notify(Problems.SUBTITLE_UNAVAILABLE)
        app.platform.report("Playback of \"$title\": a subtitle the source was to deliver did not arrive")
    }

    /**
     * Compares what happened with what was planned, once, off the player's way, after the first report has reached
     * the source. A source that keeps no account still has the engine's side to compare.
     */
    private fun askForEvidence() {
        val plan = current ?: return
        if (evidenceAsked) return
        evidenceAsked = true
        evidenceJob = scope.launch {
            delay(EVIDENCE_AFTER_MS)
            val path = plan.version.version.location.path
            val found = (plan.source as? PlaybackEvidenceSource)?.let { source -> withContext(app.background) { source.playbackEvidence(path) } }
            evidence = found
            found?.let { app.platform.report("Playback evidence: ${it.summary()}") }
            val planned = plan.planned ?: return@launch
            val compared = PlaybackComparison.of(planned, found, player.state.value)
            comparison = compared
            when {
                compared.mismatches.isNotEmpty() -> app.platform.report("Playback of \"$title\" is not what was planned: ${compared.summary()}. Playback info: ${info(planned, compared)}")
                found != null -> app.platform.report("Planned against actual: ${compared.summary()}. Playback info: ${info(planned, compared)}")
            }
        }
    }

    /**
     * The one way a run-time failure changes a plan: an attempt at the original has shown that [part] cannot play it,
     * which is an unknown resolved, and the source can convert it. It happens once for a work, keeps the track that
     * was playing, and never moves to another language. Anything else stays the failure it is (docs/product/PLAYBACK.md).
     *
     * @param from where the new plan starts, if not where the viewer is now.
     * @return whether a new plan is on its way.
     */
    private fun planAround(part: PlanPart, from: Long? = whereTheViewerIs()): Boolean {
        val plan = current ?: return false
        val planned = plan.planned ?: return false
        val requirements = plan.requirements ?: return false
        val item = itemId ?: return false
        val needed = when (part) {
            PlanPart.VIDEO -> SourceCapability.SERVER_TRANSCODE
            PlanPart.CONTAINER -> SourceCapability.SERVER_REMUX
            else -> SourceCapability.SERVER_AUDIO_CONVERSION
        }
        if (replanned || needed !in requirements.source || planned.delivery != DeliveryMode.DIRECT_PLAY) return false
        // The server has already said no: asking again would only restart the picture.
        if (PlanReason.NEGOTIATION_FAILED in planned.reasons) return false
        val track = chosenAudio ?: planned.audioIndex
        if (part == PlanPart.AUDIO && track == null) return false
        replanned = true
        app.platform.report("Playback of \"$title\": the original $part did not play, so it is being planned again")
        controller?.stop(final = false)
        replan(
            item, "Planning playback again failed", "This couldn't be played right now.", continuing = true, version = plan.version.version.id, from = from,
            audio = when {
                part == PlanPart.AUDIO -> AudioChoice.Explicit(track!!)
                // A remux carries one track: the one the viewer moved to in the player, if they did.
                part == PlanPart.CONTAINER && chosenAudio != null -> AudioChoice.Explicit(chosenAudio!!)
                else -> requirements.audio
            },
            subtitle = requirements.subtitle,
            originalFailed = requirements.originalFailed + part,
        )
        return true
    }

    /**
     * The viewer asked for a place in media the engine has said it cannot move in. A seek sent to it would go back to
     * the beginning, so none is: the source remuxes from there if it can, and otherwise the viewer is told and stays put.
     */
    private fun seekRefused(positionMs: Long) {
        if (planAround(PlanPart.CONTAINER, from = positionMs)) return
        app.notify(Problems.CANNOT_SEEK)
        app.platform.report("Playback of \"$title\": the engine cannot seek in this media")
    }

    /**
     * Playback was to start at a place and the engine, which cannot move in this media, began at the beginning. It is
     * dealt with at once, inside the first minute, where [dev.reflux.core.watch.WatchRules] still keeps the saved place.
     */
    private fun watchPlace(state: PlayerState) {
        if (placeChecked || state.status != PlayerStatus.PLAYING || state.seekable == null) return
        placeChecked = true
        val wanted = current?.request?.startPositionMs?.takeIf { it > 0 } ?: return
        if (state.seekable == true || planAround(PlanPart.CONTAINER, from = wanted)) return
        app.notify(Problems.PLACE_NOT_REACHED)
        app.platform.report("Playback of \"$title\": the engine cannot start at the saved place in this media")
    }

    /** Stops whatever a source is doing for the stream now open. */
    private suspend fun releaseStream() {
        val plan = current ?: return
        val source = plan.source as? NegotiatingSource ?: return
        withContext(app.background) { source.release(plan.version.version.location.path) }
    }

    /**
     * Try again after a failure that may pass: plans the playback afresh from where it was, as pressing Play
     * would. The source is checked, Best Version chooses again (another copy may now be the one), and the
     * handoff applies. The position reached is kept as progress first; trying again never ends a work.
     */
    fun retry() {
        val current = itemId
        if (current == null || closed || error?.canRetry != true) return
        touch()
        error = null
        waitedTooLong = false
        controller?.stop(final = false)
        replan(current, "Trying playback again failed", "This couldn't be played right now.", continuing = true)
    }

    /** Handles a semantic action while the player is open. Every action counts as "still watching". */
    fun handle(action: SemanticAction): Boolean {
        // The volume does not bring the controls up (B-207): it counts as still watching, and where the controls are showing
        // the player keeps them for as long as it keeps for any change of the volume.
        // Nor does a seek key where they are away: the timeline alone answers it (docs/product/INPUT_MODEL.md, "Player").
        if (changesVolume(action) || seeksWithControlsAway(action)) stillWatching() else touch()
        // Another command while the picture is held is no longer the hold, and is about what there was before it. Asked of the
        // session, not of the engine, which may still report the hold.
        if (boosted && !changesVolume(action)) {
            val paused = pausedBeforeBoost
            when (action) {
                SemanticAction.PLAY_PAUSE -> {
                    restore(pause = !paused)
                    return true
                }
                SemanticAction.SPEED_UP, SemanticAction.SPEED_DOWN -> {
                    val speed = PlaybackController.nextSpeed(speedBeforeBoost, up = action == SemanticAction.SPEED_UP)
                    endBoost()
                    applySpeed(speed)
                    return true
                }
                else -> endBoost()
            }
        }
        // The right stick's scene navigation takes the buttons while it is under way (B-029): A commits, B cancels,
        // left and right fine-tune by one scene; nothing else acts until it ends.
        if (sceneScrub != null) {
            keepScrubAlive()
            when (action) {
                SemanticAction.SELECT, SemanticAction.PLAY_PAUSE -> commitScrub()
                SemanticAction.BACK -> cancelScrub()
                SemanticAction.NAVIGATE_LEFT, SemanticAction.SEEK_BACKWARD -> scrubBy(-1)
                SemanticAction.NAVIGATE_RIGHT, SemanticAction.SEEK_FORWARD -> scrubBy(1)
                SemanticAction.STOP -> { cancelScrub(); close() }
                else -> Unit
            }
            return true
        }
        val open = menu
        val prompt = upNext
        when {
            action == SemanticAction.MINI_PLAYER -> if (presentation == PlayerPresentation.MINI) expand() else collapse()
            action == SemanticAction.STOP -> close()
            action == SemanticAction.FULLSCREEN -> app.platform.requestFullscreen(!app.platform.fullscreen)
            open != null -> handleInMenu(open, action)
            // The volume's level is closed first, as an open list is.
            volumePanelOpen && action == SemanticAction.BACK -> volumePanelOpen = false
            // With the level open the keys that move along a bar move this one.
            volumePanelOpen && (action == SemanticAction.NAVIGATE_LEFT || action == SemanticAction.SEEK_BACKWARD) -> stepVolume(-VOLUME_STEP)
            volumePanelOpen && (action == SemanticAction.NAVIGATE_RIGHT || action == SemanticAction.SEEK_FORWARD) -> stepVolume(VOLUME_STEP)
            // Select takes the failure's first offer, Try again where there is one; back is always the way back.
            error != null -> when {
                action == SemanticAction.BACK -> close()
                action in LEAVING -> if (error?.canRetry == true) retry() else close()
            }
            action == SemanticAction.MENU -> showMenu(defaultMenu())
            // Where the device has a mini-player, Back steps aside into it and the playback goes on; elsewhere it is the way out.
            // In a desktop window's fullscreen Back peels that layer only: the same player, in the window, with no mini-player.
            action == SemanticAction.BACK && inWindowFullscreen -> app.platform.requestFullscreen(false)
            action == SemanticAction.BACK -> if (!collapse()) close()
            action == SemanticAction.SEEK_FORWARD || action == SemanticAction.SEEK_BACKWARD -> seekKey(action, repeat = false)
            action == SemanticAction.CHAPTER_NEXT || action == SemanticAction.CHAPTER_PREVIOUS -> stepChapter(forward = action == SemanticAction.CHAPTER_NEXT)
            action == SemanticAction.PLAY_PAUSE || action == SemanticAction.SELECT -> when {
                prompt == null -> controller?.handle(SemanticAction.PLAY_PAUSE)
                prompt.asks -> continueWatching()
                else -> playNext()
            }
            // A remote, and a device whose loudness is its own keys': down is the way to everything the player offers beyond play and
            // seek, and up takes what is on offer above the controls (skipping an intro), or just brings the controls back.
            action == SemanticAction.NAVIGATE_DOWN && upAndDown == UpAndDown.LISTS -> showMenu(defaultMenu())
            action == SemanticAction.NAVIGATE_UP && upAndDown == UpAndDown.LISTS -> skippable()?.let(::skip)
            // A controller's X takes the skip on offer, and only while it is on screen: no list open (above), no Up Next in
            // its corner (RC 1 Part 2, I5). Browsing, X stays Quick View; with nothing on offer it does nothing here.
            action == SemanticAction.CONTEXT -> if (prompt == null) skippable()?.let(::skip)
            // A keyboard's and a controller's up and down are the volume (B-316).
            action == SemanticAction.NAVIGATE_UP -> if (upAndDown == UpAndDown.VOLUME) stepVolume(VOLUME_STEP)
            action == SemanticAction.NAVIGATE_DOWN -> if (upAndDown == UpAndDown.VOLUME) stepVolume(-VOLUME_STEP)
            else -> if (!volumeAction(action)) controller?.handle(action)
        }
        return true
    }

    /** Whether [action] is, now, a change of the volume: its own actions, and the arrows where they mean it. */
    private fun changesVolume(action: SemanticAction): Boolean = when (action) {
        SemanticAction.VOLUME_UP, SemanticAction.VOLUME_DOWN, SemanticAction.MUTE -> true
        SemanticAction.NAVIGATE_UP, SemanticAction.NAVIGATE_DOWN -> sceneScrub == null && menu == null && error == null && upAndDown != UpAndDown.LISTS
        else -> false
    }

    /** Whether the player's controls are up, as its overlay last drew them. */
    var controlsShown: Boolean by mutableStateOf(false)
        internal set

    private fun seeksWithControlsAway(action: SemanticAction): Boolean =
        (action == SemanticAction.SEEK_FORWARD || action == SemanticAction.SEEK_BACKWARD) &&
            !controlsShown && sceneScrub == null && menu == null && error == null && upNext == null && !volumePanelOpen

    /** What up and down are in the player, by what is in hand (docs/product/INPUT_MODEL.md, "Controller mapping"). */
    private enum class UpAndDown { VOLUME, LISTS, NOTHING }

    /**
     * A controller's are the volume on every device (B-316): its lists are on Y and Menu, and X takes an offered skip. Where the volume
     * cannot be changed from here (a stick on HDMI) they do nothing. A remote has neither Y nor X, so its are the lists and the offer.
     */
    private val upAndDown: UpAndDown get() {
        val family = app.input.controllerFamily
        val directional = app.input.modality == InputModality.DIRECTIONAL
        return when {
            directional && family != null && family != ControllerFamily.TV_REMOTE ->
                if (app.platform.systemVolume && !reachesSystemVolume) UpAndDown.NOTHING else UpAndDown.VOLUME
            directional || app.platform.systemVolume -> UpAndDown.LISTS
            else -> UpAndDown.VOLUME
        }
    }

    /** Up takes the skip on offer: a remote's, and the offer says so with an arrow. A controller's X does, which the hints name. */
    val upTakesTheOffer: Boolean get() = app.input.modality == InputModality.DIRECTIONAL && upAndDown == UpAndDown.LISTS

    private fun handleInMenu(open: PlayerMenu, action: SemanticAction) {
        // Inside a list's own second level, Back (and only Back) steps back to its first: the playback details to Advanced,
        // the seasons to the season's episodes. Left and right do not leave the details, which are not a tab.
        when {
            open.parent == PlayerMenu.ADVANCED && action == SemanticAction.BACK -> return showMenu(PlayerMenu.ADVANCED)
            open == PlayerMenu.INFO && (action == SemanticAction.NAVIGATE_LEFT || action == SemanticAction.NAVIGATE_RIGHT) -> return
            open == PlayerMenu.VIDEO_TRACK && (action == SemanticAction.NAVIGATE_LEFT || action == SemanticAction.NAVIGATE_RIGHT) -> return
            open == PlayerMenu.EPISODES && choosingSeason && action == SemanticAction.BACK -> return browseSeason(browsedSeason)
            // Subtitle appearance is a level below Subtitles: Back returns there, and left and right change the line's value.
            open == PlayerMenu.SUBTITLE_STYLE && action == SemanticAction.BACK -> return showMenu(PlayerMenu.SUBTITLES)
            open.adjusting && action == SemanticAction.NAVIGATE_LEFT -> return adjust(highlighted, -1)
            open.adjusting && action == SemanticAction.NAVIGATE_RIGHT -> return adjust(highlighted, +1)
        }
        when (action) {
            SemanticAction.NAVIGATE_UP -> highlighted = (highlighted - 1).coerceAtLeast(0)
            SemanticAction.NAVIGATE_DOWN -> highlighted = (highlighted + 1).coerceAtMost(options(open).lastIndex)
            SemanticAction.NAVIGATE_LEFT, SemanticAction.NAVIGATE_RIGHT -> {
                val all = menus()
                all.getOrNull(all.indexOf(open) + if (action == SemanticAction.NAVIGATE_RIGHT) 1 else -1)?.let(::showMenu)
            }
            SemanticAction.SELECT, SemanticAction.PLAY_PAUSE -> choose(open, highlighted)
            SemanticAction.BACK, SemanticAction.MENU -> menu = null
            else -> if (!volumeAction(action)) controller?.handle(action)
        }
    }

    /** The menu a button opens: subtitles, the one most often wanted, when there are any. */
    private fun defaultMenu(): PlayerMenu = menus().let { all -> PlayerMenu.SUBTITLES.takeIf { it in all } ?: all.first { it != PlayerMenu.EPISODES } }

    /** Back from the playback details to the list they were reached from (a pointer's or a finger's way). */
    fun backFromDetails() {
        touch()
        menu?.parent?.let(::showMenu)
    }

    /** The intro, recap, or credits the position is in, which the player offers to skip. */
    fun skippable(state: PlayerState = player.state.value): SkipSegment? =
        SkipSegments.at(SkipSegments.from(state.chapters, state.durationMs), state.positionMs)

    /** Any user activity in the player that is not a semantic action (pointer movement, scrubbing). */
    fun touch() {
        stillWatching()
        interactions++
    }

    /**
     * The viewer is there, and the controls are not asked to show: the volume's keys and wheel count as watching but do not bring
     * the controls up (B-207).
     */
    private fun stillWatching() = autoplay.onInteraction()

    // Held seek ----------------------------------------------------------------------------------

    /** What is shown on the timeline of the seek keys' last jumps; null a moment after the last. */
    var seekJump: SeekJump? by mutableStateOf(null)
        private set
    private var jumpRest: Job? = null

    /** The last press's own seek, until the engine says it is there: a quick second press starts from where the first one goes. */
    private var jumpFrom = 0L
    private var jumpGoal = 0L
    private var jumpAtMs = 0L

    /** What was already shown when the key now held went down: a hold's amount is on top of it. */
    private var jumpBefore = 0L

    private fun showJump(amountMs: Long, forward: Boolean) {
        seekJump = SeekJump(amountMs, forward, (seekJump?.serial ?: 0) + 1)
        jumpRest?.cancel()
        jumpRest = scope.launch {
            delay(SEEK_JUMP_REST_MS)
            seekJump = null
        }
    }

    private val seekHold = SeekHold()
    private var seekIdle: Job? = null

    /** Where the seek key held now would land, while one is held past its first press: the timeline shows this, not the position. */
    var seekPreview: Long? by mutableStateOf(null)
        private set

    /**
     * A seek key. Down is the ten-second seek it always was, at once. Held, it only moves the target (shown in
     * [seekPreview]), faster the longer it is held, and one seek is made when it is let go ([seekKeyReleased]) or has gone
     * quiet, so a held key is not a burst of seeks (docs/product/INPUT_MODEL.md).
     *
     * @param repeat the platform says this is the held key repeating. Where nothing is held here, it is a press (B-192).
     */
    internal fun seekKey(action: SemanticAction, repeat: Boolean, nowMs: Long = UiClock.nowMs()) {
        val direction = if (action == SemanticAction.SEEK_FORWARD) 1 else -1
        if (seeksWithControlsAway(action)) stillWatching() else touch()
        if (repeat && seekHold.repeats(direction, nowMs)) {
            val target = seekHold.repeat(nowMs) ?: return
            seekPreview = target
            showJump(jumpBefore + target - jumpFrom, forward = direction > 0)
            seekIdle?.cancel()
            seekIdle = scope.launch {
                delay(SeekHold.IDLE_MS)
                commitSeekHold()
            }
            return
        }
        seekIdle?.cancel()
        // What an earlier hold left unsaid is made first: this press starts from where the viewer is.
        commitSeekHold()
        val state = player.state.value
        // The engine may not have said yet that it is where the last press sent it: two quick presses are twenty seconds all the same.
        val underWay = seekJump != null && nowMs - jumpAtMs < SEEK_JUMP_REST_MS && abs(state.positionMs - jumpFrom) < abs(state.positionMs - jumpGoal)
        val from = if (underWay) jumpGoal else state.positionMs
        val goal = seekHold.press(direction, from, state.durationMs, nowMs)
        if (underWay) seekQuietly(goal) else controller?.handle(action)
        if (state.seekable == false) return
        jumpBefore = seekJump?.takeIf { it.forward == direction > 0 }?.amountMs ?: 0L
        jumpFrom = from
        jumpGoal = goal
        jumpAtMs = nowMs
        showJump(jumpBefore + goal - from, forward = direction > 0)
    }

    /** The seek key is let go: the one seek of a hold is made. */
    internal fun seekKeyReleased() = commitSeekHold()

    private fun commitSeekHold() {
        seekIdle?.cancel()
        val target = seekHold.release()
        seekPreview = null
        if (target != null) seekQuietly(target)
    }

    private fun cancelSeekHold() {
        seekIdle?.cancel()
        seekHold.release()
        seekPreview = null
        jumpRest?.cancel()
        seekJump = null
    }

    // Menus --------------------------------------------------------------------------------------

    /** The menus that have something to choose from for what is playing, in the order they are offered. */
    fun menus(state: PlayerState = player.state.value): List<PlayerMenu> = listOfNotNull(
        PlayerMenu.EPISODES.takeIf { seasons.sumOf { it.episodes.size } > 1 },
        PlayerMenu.CHAPTERS.takeIf { state.chapters.size > 1 },
        PlayerMenu.AUDIO.takeIf { (fileAudio() ?: state.audioTracks).size > 1 },
        PlayerMenu.SUBTITLES.takeIf { (fileSubtitles() ?: state.subtitleTracks).isNotEmpty() || sidecarsUnreadable(state) },
        PlayerMenu.SPEED,
        PlayerMenu.VOLUME.takeIf { menu == PlayerMenu.VOLUME || volumeByFocus },
        PlayerMenu.ADVANCED.takeIf { current?.planned != null },
    )

    /**
     * Whether the volume is among the lists: for a remote or a controller, and only where there is a volume to change. A device whose
     * volume is fixed (a television that leaves it to the receiver) has none, and is offered none.
     */
    private val volumeByFocus: Boolean
        get() = (app.platform.television || app.input.modality == InputModality.DIRECTIONAL) && (!app.platform.systemVolume || reachesSystemVolume)

    /** Whether [menu] can be open now: one of [menus], or the playback details reached from its last. */
    fun showable(menu: PlayerMenu, state: PlayerState = player.state.value): Boolean =
        menu in menus(state) || (menu == PlayerMenu.INFO && PlayerMenu.ADVANCED in menus(state)) ||
            (menu == PlayerMenu.SUBTITLE_STYLE && PlayerMenu.SUBTITLES in menus(state)) ||
            (menu.parent == PlayerMenu.ADVANCED && menu != PlayerMenu.INFO && PlayerMenu.ADVANCED in menus(state) && menu in advancedTargets(state))

    private fun info(planned: dev.reflux.core.playback.PlannedPlayback, compared: PlaybackComparison) = PlaybackReport.summary(PlaybackReport.of(planned, compared, player.state.value))

    /**
     * What this device can do, each with where the answer comes from, and the outputs this playback used once it started
     * (PLAY-14): never a claim without an observation or a named fact of the engine.
     */
    internal fun capabilityLines(state: PlayerState = player.state.value): List<MenuOption> =
        CapabilityFacts.lines(player.capabilities.facts, state.output).map { MenuOption(it.substringAfter(": "), it.substringBefore(": ")) }

    /** Why this playback is what it is, in words, for the Playback info list (PlaybackReport). */
    fun report(state: PlayerState = player.state.value): List<PlaybackReport.Line> =
        current?.planned?.let { PlaybackReport.of(it, comparison, state) }.orEmpty()

    /**
     * A local video with no subtitle in it, on a device that cannot read the files beside it: the subtitle list is there to say
     * so, not to look empty or to offer what cannot be had (DECISIONS.md, 2026-10-17). A network source's files are read as
     * ever.
     */
    private fun sidecarsUnreadable(state: PlayerState): Boolean =
        !app.platform.readsSidecarSubtitles && state.subtitleTracks.isEmpty() && current?.source?.descriptor?.locality == SourceLocality.DEVICE

    /** A converted stream carries one audio track and no subtitles: what can be chosen is what the file has. */
    private val converted: Boolean get() = current?.planned?.let { it.delivery != DeliveryMode.DIRECT_PLAY } == true

    private fun fileAudio(): List<PlayerTrack>? = if (!converted) null else current?.version?.version?.stream?.audio?.mapIndexed { index, track ->
        PlayerTrack(index.toString(), TrackType.AUDIO, track.language, codec = track.codec.name.lowercase(), channels = track.channels, default = track.default, position = index)
    }

    private fun fileSubtitles(): List<PlayerTrack>? {
        if (!converted) return null
        val version = current?.version?.version ?: return null
        return version.stream.subtitles.mapIndexed { index, track ->
            PlayerTrack("e$index", TrackType.SUBTITLE, track.language, codec = track.format.name.lowercase(), forced = track.forced, hearingImpaired = track.hearingImpaired, position = index)
        } + version.externalSubtitles.mapIndexed { index, track ->
            PlayerTrack("x$index", TrackType.SUBTITLE, track.language, codec = track.format.name.lowercase(), forced = track.forced, hearingImpaired = track.hearingImpaired, external = true, position = index)
        }
    }

    /** Another track of a converted stream is another stream, from where the viewer is. */
    private fun chooseInFile(audio: AudioChoice?, subtitle: SubtitleChoice?) {
        val plan = current ?: return
        val requirements = plan.requirements ?: return
        val item = itemId ?: return
        touch()
        val place = whereTheViewerIs()
        when (subtitle) {
            SubtitleChoice.Off -> remember(SubtitlePreference.OFF)
            is SubtitleChoice.Explicit -> fileSubtitles()?.let { all ->
                all.firstOrNull { it.position == subtitle.index && it.external == subtitle.external }?.let { remember(SubtitlePreference.of(it, all)) }
            }
            else -> Unit
        }
        controller?.stop(final = false)
        replan(
            item, "Changing a track failed", "That track couldn't be played right now.", continuing = true, version = plan.version.version.id, from = place,
            audio = audio ?: requirements.audio, subtitle = subtitle ?: requirements.subtitle, originalFailed = requirements.originalFailed,
        )
    }

    private fun trackOptions(tracks: List<PlayerTrack>, selected: (PlayerTrack) -> Boolean): List<MenuOption> =
        tracks.zip(Formatting.tracks(tracks)) { track, name -> MenuOption(name, selected = selected(track)) }

    fun options(menu: PlayerMenu, state: PlayerState = player.state.value): List<MenuOption> = when (menu) {
        PlayerMenu.EPISODES -> episodeOptions()
        PlayerMenu.CHAPTERS -> {
            val current = state.chapters.indexOfLast { it.startMs <= state.positionMs }
            state.chapters.mapIndexed { index, chapter ->
                MenuOption(chapter.title?.takeIf { it.isNotBlank() } ?: "Chapter ${index + 1}", Formatting.clock(chapter.startMs), index == current)
            }
        }
        PlayerMenu.AUDIO -> fileAudio()?.let { trackOptions(it) { track -> track.position == current?.planned?.audioIndex } }
            ?: trackOptions(state.audioTracks) { it.id == state.selectedAudioId }
        PlayerMenu.SUBTITLES -> if (sidecarsUnreadable(state)) listOf(MenuOption(Problems.SIDECARS_UNREADABLE)) else (fileSubtitles()?.let { tracks ->
            val planned = current?.planned
            listOf(MenuOption("Off", selected = planned?.subtitleIndex == null)) +
                trackOptions(tracks) { it.position == planned?.subtitleIndex && it.external == planned?.subtitleExternal }
        } ?: (
            listOf(MenuOption("Off", selected = state.selectedSubtitleId == null)) +
                trackOptions(state.subtitleTracks) { it.id == state.selectedSubtitleId }
            )) + MenuOption(SUBTITLE_APPEARANCE, "Size, colour, place", opens = true)
        PlayerMenu.SUBTITLE_STYLE -> styleLines(state).map { it.second }
        PlayerMenu.INFO -> report(state).map { MenuOption(it.text, it.heading) } + capabilityLines(state)
        PlayerMenu.ADVANCED -> listOf(MenuOption(PLAYBACK_DETAILS, "How this is playing", opens = true)) + advancedTargets(state).drop(1).map { target ->
            when (target) {
                PlayerMenu.PICTURE -> MenuOption(target.title, PictureMenu.summary(picture) ?: "Aspect, zoom, colour", opens = true)
                PlayerMenu.SUBTITLE_DELAY -> MenuOption(target.title, subtitleDelayTenths.takeIf { it != 0 }?.let(SubtitleDelay::label) ?: "Early or late", opens = true)
                else -> MenuOption(target.title, "${state.videoTracks.size} pictures", opens = true)
            }
        }
        PlayerMenu.PICTURE -> pictureLines().map { it.second }
        PlayerMenu.SUBTITLE_DELAY -> SubtitleTimingMenu.lines(subtitleDelayTenths)
        PlayerMenu.VIDEO_TRACK -> state.videoTracks.mapIndexed { index, track -> MenuOption(PictureMenu.videoTrackName(track, index), selected = track.id == state.selectedVideoId) }
        PlayerMenu.VOLUME -> volumeReading(state).let { listOf(MenuOption("Louder"), MenuOption("Quieter"), MenuOption(if (it.muted) "Unmute" else "Mute")) }
        PlayerMenu.SPEED -> {
            val current = PlaybackController.SPEEDS.minBy { abs(it - state.speed) }
            PlaybackController.SPEEDS.map { MenuOption(if (it == 1.0) "Normal" else Formatting.speed(it), selected = it == current) }
        }
    }

    /** Opens [menu] on what is in effect now, or closes it when it is already open. */
    fun toggleMenu(menu: PlayerMenu) {
        touch()
        if (this.menu == menu) this.menu = null else showMenu(menu)
    }

    fun closeMenu() {
        menu = null
    }

    private fun episodeLabel(entry: LibraryEntry): String = (entry.item as? Episode)?.let { "${Formatting.episodeNumber(it)} · ${it.title}" } ?: entry.item.title

    /** Whether the episode browser has more than one season, and so a first line that changes which it shows. */
    private val seasonLine: Boolean get() = seasons.size > 1

    /**
     * The episode browser's lines: while [choosingSeason], the seasons; otherwise the browsed season's name (a line that
     * leads to the seasons, where there are several), then its episodes, the one playing marked.
     */
    private fun episodeOptions(): List<MenuOption> {
        if (choosingSeason) return seasons.mapIndexed { index, season -> MenuOption(season.title, if (season.episodes.size == 1) "1 episode" else "${season.episodes.size} episodes", selected = index == browsedSeason) }
        val season = seasons.getOrNull(browsedSeason) ?: return emptyList()
        val playing = itemId
        val episodes = season.episodes.map { entry ->
            val watched = entry.watchState?.completed == true
            MenuOption(episodeLabel(entry), if (entry.item.id == playing) "Playing" else "Watched".takeIf { watched }, selected = entry.item.id == playing)
        }
        return if (seasonLine) listOf(MenuOption(season.title, "Change season", opens = true)) + episodes else episodes
    }

    /** The season of the episode playing, by its place in [seasons]. */
    private fun playingSeason(): Int = seasons.indexOfFirst { season -> season.episodes.any { it.item.id == itemId } }.coerceAtLeast(0)

    private fun showMenu(menu: PlayerMenu) {
        if (menu == PlayerMenu.EPISODES) {
            browsedSeason = playingSeason()
            choosingSeason = false
        }
        // The season line is the first; the episode playing is where the list opens.
        highlighted = options(menu).indexOfFirst { it.selected }.coerceAtLeast(if (menu == PlayerMenu.EPISODES && seasonLine) 1 else 0)
        this.menu = menu
        volumePanelOpen = false
    }

    /** The episode browser goes from its seasons to one season's episodes, or back; the menu stays open. */
    private fun browseSeason(index: Int) {
        browsedSeason = index.coerceIn(0, (seasons.size - 1).coerceAtLeast(0))
        choosingSeason = false
        highlighted = options(PlayerMenu.EPISODES).indexOfFirst { it.selected }.takeIf { it >= 0 } ?: if (seasonLine) 1 else 0
    }

    /** Puts option [index] of [menu] into effect and closes the menu. */
    fun choose(menu: PlayerMenu, index: Int) {
        val state = player.state.value
        when (menu) {
            PlayerMenu.EPISODES -> when {
                choosingSeason -> return browseSeason(index)
                seasonLine && index == 0 -> {
                    choosingSeason = true
                    highlighted = browsedSeason
                    return
                }
                else -> seasons.getOrNull(browsedSeason)?.episodes?.getOrNull(index - if (seasonLine) 1 else 0)?.let { entry ->
                    if (entry.item.id != itemId) switchTo(entry)
                }
            }
            PlayerMenu.CHAPTERS -> state.chapters.getOrNull(index)?.let { seekTo(it.startMs) }
            PlayerMenu.AUDIO -> {
                val inFile = fileAudio()
                if (inFile != null) inFile.getOrNull(index)?.let { rememberAudio(it.language); chooseInFile(AudioChoice.Explicit(index), null) } else state.audioTracks.getOrNull(index)?.let { selectAudio(it.id) }
            }
            PlayerMenu.SUBTITLES -> {
                val inFile = fileSubtitles()
                when {
                    // The one line says why; there is nothing to choose.
                    sidecarsUnreadable(state) -> Unit
                    // The last line leads to how they look; the menu stays open, a level down.
                    index == options(PlayerMenu.SUBTITLES, state).lastIndex -> return showMenu(PlayerMenu.SUBTITLE_STYLE)
                    inFile == null -> if (index == 0) selectSubtitle(null) else state.subtitleTracks.getOrNull(index - 1)?.let { selectSubtitle(it.id) }
                    index == 0 -> chooseInFile(null, SubtitleChoice.Off)
                    else -> inFile.getOrNull(index - 1)?.let { chooseInFile(null, SubtitleChoice.Explicit(it.position!!, it.external)) }
                }
            }
            PlayerMenu.SPEED -> PlaybackController.SPEEDS.getOrNull(index)?.let(::setSpeed)
            // Pressed again and again: the list stays, and shows the level.
            PlayerMenu.VOLUME -> return run {
                touch()
                when (index) {
                    0 -> stepVolume(VOLUME_STEP)
                    1 -> stepVolume(-VOLUME_STEP)
                    2 -> toggleMute()
                }
            }
            // Read, not chosen.
            PlayerMenu.INFO -> Unit
            PlayerMenu.ADVANCED -> return run { advancedTargets(state).getOrNull(index)?.let(::showMenu) }
            PlayerMenu.VIDEO_TRACK -> state.videoTracks.getOrNull(index)?.let { touch(); player.selectVideo(it.id) }
            PlayerMenu.PICTURE, PlayerMenu.SUBTITLE_DELAY -> return adjust(index, +1)
            // A setting's next value, and the list stays open to see it.
            PlayerMenu.SUBTITLE_STYLE -> return adjust(index, +1)
        }
        this.menu = null
    }

    // Subtitle appearance (RC 1 Part 2, J) ---------------------------------------------------------

    /** The lines of Subtitle appearance: what each is, and how it reads now. */
    private enum class StyleLine { NOTE, SIZE, POSITION, TEXT, BACKGROUND, OPACITY, OUTLINE, SHADOW, STYLED, RESET }

    /** The kind of the subtitle showing now, which decides what of the style it takes; text when none shows. */
    fun subtitleKind(state: PlayerState = player.state.value): SubtitleKind {
        val planned = current?.planned
        val codec = fileSubtitles()?.firstOrNull { it.position == planned?.subtitleIndex && it.external == planned?.subtitleExternal }?.codec
            ?: state.subtitleTracks.firstOrNull { it.id == state.selectedSubtitleId }?.codec
        return SubtitleKind.of(codec).let { if (it == SubtitleKind.STYLED && !player.keepsStyledSubtitles) SubtitleKind.TEXT else it }
    }

    private fun styleLines(state: PlayerState): List<Pair<StyleLine, MenuOption>> {
        val style = app.subtitleStyle
        val kind = subtitleKind(state)
        val colours = kind.recolourable(style)
        // Where the subtitle showing cannot take a line's change, the line still keeps the profile's choice for the others, and says so.
        val later = " · not this subtitle"
        fun line(line: StyleLine, label: String, value: String, applies: Boolean = true) = line to MenuOption(label, value + if (applies) "" else later, adjusts = true)
        return listOfNotNull(
            when (kind) {
                SubtitleKind.IMAGE -> StyleLine.NOTE to MenuOption("This subtitle is a picture: its colours, outline and background can't change.", inert = true)
                SubtitleKind.STYLED -> if (style.restyleStyled) null else StyleLine.NOTE to MenuOption("This subtitle has its own styles: its size and place change; its look stays as made.", inert = true)
                SubtitleKind.TEXT -> null
            },
            line(StyleLine.SIZE, "Size", "${style.size}%"),
            line(StyleLine.POSITION, "Position", if (style.position == 0) "Lowest" else "Raised ${style.position}%"),
            line(StyleLine.TEXT, "Text colour", style.text.label, colours),
            line(StyleLine.BACKGROUND, "Background", style.background?.label ?: "None", colours),
            style.background?.let { line(StyleLine.OPACITY, "Background opacity", "${style.backgroundOpacity}%", colours) },
            line(StyleLine.OUTLINE, "Outline", style.outline.label, colours),
            line(StyleLine.SHADOW, "Shadow", if (style.shadow) "On" else "Off", colours),
            line(StyleLine.STYLED, "Styled subtitles", if (style.restyleStyled) "Use this style" else "Keep their own look"),
            (StyleLine.RESET to MenuOption("Reset to default", if (style.isDefault) "In use" else null)),
        )
    }

    /** How far its lines have been stepped, on (+) and back (−): which way a value that changes goes (UX-09). */
    internal var stepped by mutableStateOf(0)
        private set

    /** Steps line [index] of Subtitle appearance by [by] (wrapping round its values), or resets, and keeps it for the profile. */
    fun adjust(index: Int, by: Int) {
        touch()
        stepped += by
        when (menu) {
            PlayerMenu.PICTURE -> return adjustPicture(index, by)
            PlayerMenu.SUBTITLE_DELAY -> return adjustDelay(index, by)
            else -> adjustStyle(index, by)
        }
    }

    private fun adjustStyle(index: Int, by: Int) {
        val (line, _) = styleLines(player.state.value).getOrNull(index) ?: return
        val style = app.subtitleStyle
        fun <T> List<T>.step(current: T): T = this[((indexOf(current).coerceAtLeast(0) + by) % size + size) % size]
        val changed = when (line) {
            StyleLine.NOTE -> return
            StyleLine.SIZE -> style.copy(size = SubtitleStyle.SIZES.step(style.size))
            StyleLine.POSITION -> style.copy(position = SubtitleStyle.POSITIONS.step(style.position))
            StyleLine.TEXT -> style.copy(text = TEXT_COLOURS.step(style.text))
            StyleLine.BACKGROUND -> style.copy(background = BACKGROUNDS.step(style.background))
            StyleLine.OPACITY -> style.copy(backgroundOpacity = SubtitleStyle.OPACITIES.step(style.backgroundOpacity))
            StyleLine.OUTLINE -> style.copy(outline = SubtitleOutline.entries.step(style.outline))
            StyleLine.SHADOW -> style.copy(shadow = !style.shadow)
            StyleLine.STYLED -> style.copy(restyleStyled = !style.restyleStyled)
            StyleLine.RESET -> SubtitleStyle.DEFAULT
        }
        app.setSubtitleStyle(changed)
        // The highlight stays on the line that changed, though a line above it (the note) may come or go.
        highlighted = styleLines(player.state.value).indexOfFirst { it.first == line }.coerceAtLeast(0)
    }

    /** The profile's subtitle style, given to this session's engine (at its start, and whenever it changes). */
    internal fun applySubtitleStyle(style: SubtitleStyle) = player.setSubtitleStyle(style)

    // Picture, video track and subtitle timing (PLAY-09, PLAY-12, SUB-03) ----------------------------------

    /**
     * The viewer's picture controls. Colour stays across this session's titles, where the screen is the cause; aspect, zoom and
     * deinterlacing are put back with the next title, where the file is.
     */
    var picture by mutableStateOf(PictureAdjust.DEFAULT)
        private set

    /** How late (positive) or early subtitles show, in tenths of a second, for the title playing. */
    var subtitleDelayTenths by mutableIntStateOf(0)
        private set

    /** What this session's engine can do of the picture controls. */
    val pictureAbilities: PictureAbilities get() = player.pictureAbilities

    /** The picture playing is HDR, which the colour controls do not mix with. */
    val hdrPicture: Boolean get() = current?.version?.version?.stream?.video?.dynamicRange.let { it != null && it != DynamicRange.SDR }

    /** The lists Advanced leads to beyond the playback details, with the first line (the details) first, for what is playing. */
    private fun advancedTargets(state: PlayerState): List<PlayerMenu> = listOfNotNull(
        PlayerMenu.INFO,
        PlayerMenu.PICTURE.takeIf { player.pictureAbilities != PictureAbilities.NONE },
        PlayerMenu.SUBTITLE_DELAY.takeIf { player.supportsSubtitleDelay && state.selectedSubtitleId != null },
        PlayerMenu.VIDEO_TRACK.takeIf { state.videoTracks.size > 1 },
    )

    internal fun pictureLines() = PictureMenu.lines(picture, player.pictureAbilities, hdrPicture)

    private fun adjustPicture(index: Int, by: Int) {
        val (line, _) = pictureLines().getOrNull(index) ?: return
        // A colour control cannot move for an HDR picture: the line says why, and stays where it is.
        if (hdrPicture && line in COLOUR_LINES) return
        picture = PictureMenu.step(picture, line, by, hdrPicture)
        applyPicture()
        highlighted = pictureLines().indexOfFirst { it.first == line }.coerceAtLeast(0)
    }

    /** Gives the engine the picture as chosen; for an HDR picture without the colour controls, which do not mix with it. */
    private fun applyPicture() = player.setPicture(if (hdrPicture) picture.withoutColour() else picture)

    private fun adjustDelay(index: Int, by: Int) {
        subtitleDelayTenths = when (index) {
            0 -> SubtitleDelay.step(subtitleDelayTenths, by)
            else -> 0
        }
        player.setSubtitleDelay(SubtitleDelay.seconds(subtitleDelayTenths))
        highlighted = index.coerceIn(0, 1)
        app.notify("Subtitles " + SubtitleDelay.spoken(subtitleDelayTenths))
    }

    /** Puts what belongs to the title back for the next one: its speed, its subtitle delay, and the file's own picture controls. */
    private fun startTitleAfresh() {
        boosted = false
        holders.clear()
        boostEndedMs = Long.MIN_VALUE
        player.setSpeed(1.0)
        speedNow = 1.0
        refusedSaid = false
        applyOutputChoices()
        subtitleDelayTenths = 0
        player.setSubtitleDelay(0.0)
        picture = picture.copy(aspect = PictureAspect.ORIGINAL, zoom = 0, deinterlace = false)
        applyPicture()
    }

    // Chapters (PLAY-10) ---------------------------------------------------------------------------

    /** Goes to the next or the previous chapter, and says its name. Nothing happens where there is no chapter to go to. */
    fun stepChapter(forward: Boolean) {
        touch()
        val state = player.state.value
        val target = if (forward) ChapterSteps.next(state.chapters, state.positionMs)
        else ChapterSteps.previous(state.chapters, state.positionMs) ?: state.chapters.minByOrNull { it.startMs }
        if (target == null) return
        if (state.seekable == false) return seekRefused(target.startMs)
        player.seekTo(target.startMs)
        app.notify(ChapterSteps.name(state.chapters, target))
    }

    // Scene previews and the right stick (B-030, B-029) ------------------------------------------

    /** The version's scene previews, for the timeline and the right stick; replaced with each playback loaded. */
    var previews: TrickplayPreviews? by mutableStateOf(null)
        private set

    /** The right stick's scene navigation, while it is under way. */
    var sceneScrub: SceneScrub? by mutableStateOf(null)
        private set

    private val stepper = dev.reflux.core.input.StickStepper()
    private var stickValue = 0f
    private var stickTicker: Job? = null

    private fun startPreviews(plan: PlaybackPlan) {
        previews?.stop()
        previews = TrickplayPreviews(scope, app.background, plan.source, plan.version.version.location.path, app.trickplaySheets).also { it.start() }
    }

    /**
     * The right stick of the controller in hand, at [value] (−1 to 1): pushed past its dead zone in the full player, it
     * moves through the scenes, a preview at a time where the version has previews ([TrickplayPreviews]), and
     * [FALLBACK_SCENE_MS] at a time where it has none. A commits; B cancels; nothing moves playback before that.
     */
    internal fun rightStick(value: Float) {
        if (closed || menu != null || error != null || presentation != PlayerPresentation.FULL) return
        // At rest it reports too; pushed, it is another command.
        if (kotlin.math.abs(value) > 0.5f) endBoost()
        stickValue = value
        // The push itself steps at once, so a flick released before the next look is still one scene; holding is timed below.
        val pushedAt = UiClock.nowMs()
        stepper.update(value, pushedAt).let { steps -> if (steps != 0) scrubBy(steps) }
        if (stickTicker == null && stepper.engaged) {
            // Only while the stick is held: a released stick leaves nothing running but the scrub's own idle timer.
            stickTicker = scope.launch {
                try {
                    while (stepper.engaged) {
                        delay(STICK_TICK_MS)
                        val now = UiClock.nowMs()
                        val steps = stepper.update(stickValue, now)
                        if (steps != 0) scrubBy(steps)
                    }
                } finally {
                    stickTicker = null
                }
            }
        }
    }

    /** Ends a scene navigation left alone for [SCRUB_IDLE_MS], without seeking: nothing is committed by accident. */
    private var scrubIdle: Job? = null

    private fun keepScrubAlive() {
        scrubIdle?.cancel()
        scrubIdle = scope.launch {
            delay(SCRUB_IDLE_MS)
            cancelScrub()
        }
    }

    /** The family of the controller in hand, for naming its buttons; Xbox's names where none has been used. */
    internal fun controllerFamily(): dev.reflux.core.input.ControllerFamily =
        app.input.controllerFamily ?: dev.reflux.core.input.ControllerFamily.XBOX

    /** The controller holding the stick went away, or Reflux was left: the scrub ends without seeking. */
    internal fun stickLost() {
        stepper.reset()
        stickValue = 0f
        if (sceneScrub != null) cancelScrub()
    }

    private fun scrubBy(steps: Int) {
        val state = player.state.value
        val duration = state.durationMs?.takeIf { it > 0 } ?: return
        if (state.seekable == false) return seekRefused(state.positionMs)
        val manifest = previews?.manifest
        val from = sceneScrub?.targetMs ?: state.positionMs
        val target = if (manifest != null) manifest.frame(manifest.frameAt(from).index + steps).timeMs else from + steps * FALLBACK_SCENE_MS
        val clamped = target.coerceIn(0, duration)
        sceneScrub = SceneScrub(sceneScrub?.originMs ?: state.positionMs, clamped)
        keepScrubAlive()
        previews?.want(clamped)
        touch()
    }

    /** Seeks to the scene chosen with the right stick (A). */
    fun commitScrub() {
        val scrub = sceneScrub ?: return
        endScrub()
        seekTo(scrub.targetMs)
    }

    /** Leaves the scene navigation without seeking (B): playback goes on from where it is. */
    fun cancelScrub() {
        if (sceneScrub == null) return
        endScrub()
        touch()
    }

    private fun endScrub() {
        scrubIdle?.cancel()
        scrubIdle = null
        sceneScrub = null
        previews?.want(null)
    }

    // Direct controls ----------------------------------------------------------------------------

    fun seekTo(positionMs: Long) {
        touch()
        seekQuietly(positionMs)
    }

    /** The seek without the controls: a seek key has said already that the viewer is there. */
    private fun seekQuietly(positionMs: Long) {
        cancelUpNext()
        val target = positionMs.coerceAtLeast(0)
        if (player.state.value.seekable == false) seekRefused(target) else player.seekTo(target)
    }

    fun skip(segment: SkipSegment) = seekTo(segment.endMs)

    /** Sets the volume to [volume] (0 to 100), from the bar beside the speaker or a screen reader. */
    fun setVolume(volume: Int) {
        touch()
        writeVolume(volume)
    }

    private fun writeVolume(volume: Int) {
        val level = volume.coerceIn(0, 100)
        val port = reachablePort()
        if (port == null) {
            player.setVolume(level)
            if (level > 0) player.setMuted(false)
        } else {
            port.setLevel(level)
            if (level > 0 && port.volume.value?.muted == true) port.setMuted(false)
        }
        volumeNudge++
    }

    /** Plays at [speed] from now on. Chosen during a hold it ends the hold, and it is the chosen speed that stays. */
    fun setSpeed(speed: Double) {
        touch()
        endBoost()
        boostEndedMs = Long.MIN_VALUE
        applySpeed(speed)
    }

    /** The picture, a key, a remote's OK or a controller's trigger is held, and it plays at [BOOST_SPEED] for as long (PLAY-22, B-375). */
    var boosted by mutableStateOf(false)
        private set

    /** What holds it now. The first of them begins the double speed, and it lasts until the last has let go. */
    private val holders = HashSet<Any>()
    private var boostEndedMs = Long.MIN_VALUE
    private var speedBeforeBoost = 1.0
    private var pausedBeforeBoost = false

    /** Whether holding means double speed now: there is a picture with nothing over it. */
    internal val canBoost: Boolean
        get() = !closed && player.state.value.status in BOOSTABLE && presentation == PlayerPresentation.FULL && menu == null && error == null &&
            upNext == null && sceneScrub == null

    /**
     * [by] holds the picture, which plays at [BOOST_SPEED] until everything that holds it has let go ([endBoost]), a paused film
     * too. False, and nothing happens, unless there is a picture with nothing over it.
     */
    fun startBoost(by: Any = POINTER): Boolean {
        if (!canBoost) return false
        stillWatching()
        holders += by
        if (boosted) return true
        val state = player.state.value
        cancelSeekHold()
        // Right after another hold the engine may still say its speed; what there was is known.
        if (boostEndedMs == Long.MIN_VALUE || UiClock.nowMs() - boostEndedMs > ENGINE_SETTLES_MS) speedBeforeBoost = state.speed
        pausedBeforeBoost = state.status == PlayerStatus.PAUSED
        boosted = true
        applySpeed(BOOST_SPEED)
        if (pausedBeforeBoost) player.play()
        return true
    }

    /** [by] has let go. With nothing else holding it, what there was is back. */
    fun endBoost(by: Any) {
        if (holders.remove(by) && holders.isEmpty()) endBoost()
    }

    /** The hold is over, whatever still holds: the player is left, it stops by itself, or something else was asked of it. */
    fun endBoost() = restore(pause = pausedBeforeBoost)

    private fun restore(pause: Boolean) {
        holders.clear()
        if (!boosted) return
        boosted = false
        boostEndedMs = UiClock.nowMs()
        // The pause first, so that nothing of what follows is heard at the other speed.
        if (pause && player.state.value.status in BOOSTABLE) player.pause()
        applySpeed(speedBeforeBoost)
    }

    private fun applySpeed(speed: Double) {
        player.setSpeed(speed)
        speedNow = speed
        if (app.platform.offersPassthroughChoice) player.setAudioPassthrough(PassthroughPolicy.effective(app.passthroughFormats, speed))
    }

    /** Switches the audio track. A track the engine no longer offers is refused with a word, not silently. */
    fun selectAudio(trackId: String) {
        touch()
        val track = player.state.value.audioTracks.firstOrNull { it.id == trackId } ?: return app.notify(Problems.TRACK_GONE)
        chosenAudio = track.position
        player.selectAudio(trackId)
        rememberAudio(track.language)
    }

    /** The language the viewer last chose for this work's sound, kept for the show: the next episode starts in it (PLAY-11). */
    internal var audioPreference: AudioPreference? = null
        private set

    private fun audioWork(item: MediaItem?, fallback: MediaId): MediaId = (item as? Episode)?.showId ?: item?.id ?: fallback

    /** Keeps [language] as the sound of this work, as the viewer's own choice and for them alone; nothing is kept for a track with none. */
    private fun rememberAudio(language: String?) {
        val item = itemId ?: return
        val preference = language?.takeIf { it.length in 2..3 }?.let { AudioPreference(it.lowercase()) } ?: return
        audioPreference = preference
        val work = audioWork(entry?.item, item)
        scope.launch { app.read { setProfileSetting(AudioPreference.key(work.value), preference.encode()) } }
    }

    /** [plan]'s request, with the sound the viewer kept for this work where the file plays as it is and has it. */
    private fun withKeptAudio(plan: PlaybackPlan): PlaybackRequest {
        val kept = audioPreference
        if (kept == null || plan.planned?.delivery != DeliveryMode.DIRECT_PLAY) return plan.request
        val directive = kept.applyTo(plan.version.version.stream.audio, plan.request.tracks) ?: return plan.request
        return plan.request.copy(tracks = directive)
    }

    /** Selects a subtitle track, or turns subtitles off with null. */
    fun selectSubtitle(trackId: String?) {
        touch()
        val chosen = trackId?.let { id -> player.state.value.subtitleTracks.firstOrNull { it.id == id } ?: return app.notify(Problems.TRACK_GONE) }
        player.selectSubtitle(trackId)
        remember(SubtitlePreference.of(chosen, player.state.value.subtitleTracks))
    }

    /** Keeps what the viewer chose for this work's subtitles, as theirs: the next episode and the next version start from it. */
    private fun remember(preference: SubtitlePreference) {
        val item = itemId ?: return
        scope.launch { app.read { rememberSubtitle(item, preference, owner) } }
    }

    /** How much of the bottom of the window (0–1) the controls cover; subtitles are kept above it. */
    var subtitleClearance by mutableFloatStateOf(0f)
        private set

    /** Keeps subtitles above the bottom [fraction] of the window while the controls show there; 0 when they do not. */
    fun keepSubtitlesClear(fraction: Float) {
        val clearance = fraction.coerceIn(0f, 1f)
        if (clearance == subtitleClearance) return
        subtitleClearance = clearance
        player.setSubtitleClearance(clearance)
    }

    fun playNext() = switchTo(next)

    fun playPrevious() = switchTo(previous)

    /** Dismisses the post-play prompt and stays on the finished episode. */
    fun cancelUpNext() {
        countdown?.cancel()
        upNext = null
    }

    /** Answers "still watching?" with yes. */
    fun continueWatching() {
        autoplay.onStillWatching()
        playNext()
    }

    /** Returns once every position reported so far has been written to the library. */
    suspend fun recorded() {
        reporter?.flush()
    }

    /**
     * Leaves the player: records the position, releases the engine, and returns to browsing. The player UI
     * disappears at once; the returned job completes when the position is saved and the engine released.
     */
    fun close(): Job {
        closing?.let { return it }
        endScrub()
        previews?.stop()
        countdown?.cancel()
        cancelSeekHold()
        endBoost()
        rememberVolume()
        controller?.stop()
        scope.cancel()
        if (app.platform.fullscreen != wasFullscreen) app.platform.requestFullscreen(wasFullscreen)
        val pending = reporter
        val stream = current
        val played = itemId
        val release = app.scope.launch(start = CoroutineStart.LAZY) {
            try {
                pending?.flush()
                app.invalidate()
                (stream?.source as? NegotiatingSource)?.let { withContext(app.background) { it.release(stream.version.version.location.path) } }
            } finally {
                played?.let(app.library::playbackEnded)
                try {
                    app.platform.releasePlayer(player)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    app.platform.report("Releasing the playback engine failed", e)
                }
            }
        }
        closing = release
        app.playbackClosed(this, release)
        release.start()
        return release
    }

    private fun switchTo(target: LibraryEntry?): Boolean {
        if (target == null || closed) return false
        replan(target.item.id, "Moving to another episode failed", "That episode couldn't be played right now.", episodeSwitch = true)
        return true
    }

    /**
     * Playback that cannot go on to the episode asked for is a stated failure where the session is, not a silent end: the
     * finished episode's place is kept, and whoever holds the session (the full player, the dock, the system's window)
     * says so and offers the way out.
     */
    private fun failedToSwitch(message: String) {
        countdown?.cancel()
        upNext = null
        menu = null
        error = PlaybackError(message, null, canRetry = false)
        app.platform.report("Playback of \"$title\" could not go on: $message")
    }

    /**
     * The same film, carrying on: this is the viewer's place now, not progress to come back to. The rules for that
     * would drop the first minute, and doubt a place on a stream that runs a little longer than its file.
     */
    private fun whereTheViewerIs(): Long? = player.state.value.positionMs.takeIf { it > 0 }

    /** Plans [itemId] as Play does and plays it here; when nothing can be played, says why and leaves. */
    private fun replan(
        itemId: MediaId,
        failure: String,
        notice: String,
        continuing: Boolean = false,
        version: VersionId? = null,
        audio: AudioChoice = AudioChoice.Automatic,
        subtitle: SubtitleChoice = SubtitleChoice.Automatic,
        originalFailed: Set<PlanPart> = emptySet(),
        from: Long? = null,
        episodeSwitch: Boolean = false,
    ) {
        countdown?.cancel()
        upNext = null
        scope.launch {
            try {
                // What was recorded so far is written before the plan reads the work's progress.
                reporter?.flush()
                releaseStream()
                val plan = app.read {
                    planPlayback(itemId, app.platform.device, app.sources, versionId = version, continuing = continuing, preferences = app.viewer, audio = audio, subtitle = subtitle, originalFailed = originalFailed, scope = libraryScope, profile = owner)
                }
                if (plan == null) {
                    val reason = app.read { unplayableReason(itemId, app.platform.device, app.sources, app.viewer, libraryScope) }
                    if (episodeSwitch) failedToSwitch(reason) else {
                        app.notify(reason)
                        close()
                    }
                } else {
                    load(if (from == null) plan else plan.copy(request = plan.request.copy(startPositionMs = from)))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                app.platform.report(failure, e)
                if (episodeSwitch) failedToSwitch(notice) else {
                    app.notify(notice)
                    close()
                }
            }
        }
    }

    private fun onState(state: PlayerState) {
        if (state.status == PlayerStatus.PLAYING || state.status == PlayerStatus.PAUSED) {
            begun = true
            // Data came back: a wait that had become a failure was only a wait after all.
            if (waitedTooLong) {
                waitedTooLong = false
                error = null
            }
        }
        // The end, a failure or another film under a held picture ends the hold; the finger may stay where it is.
        if (boosted && state.status !in BOOSTABLE) endBoost()
        watchWaiting(state.status)
        watchSilence(state)
        watchPassthrough(state)
        watchSubtitles(state)
        watchPlace(state)
        if (state.status == PlayerStatus.PLAYING) askForEvidence()
        when (state.status) {
            PlayerStatus.ENDED -> if (!endHandled) {
                endHandled = true
                onEnded()
            }
            PlayerStatus.ERROR -> if (error == null) onFailed(state)
            else -> Unit
        }
    }

    /**
     * An engine's own failure, shown when it comes. A source that could not be reached once playback had
     * begun is the source stopping, whether the engine gave up by itself (Media3's read timeout) or the
     * stream ended short: it reads as the waiting limit does and offers the same Try again.
     */
    private fun onFailed(state: PlayerState) {
        if (state.failure == PlaybackFailure.UNSUPPORTED && planAround(PlanPart.VIDEO)) return
        val unreachable = state.failure == PlaybackFailure.UNREACHABLE
        val message = if (unreachable && begun) Problems.SOURCE_STOPPED else Problems.playback(state.failure, state.unsupportedVideoCodecs)
        // A file still being copied may be whole at the next try.
        val again = unreachable || state.failure == PlaybackFailure.INCOMPLETE
        error = PlaybackError(message, state.error, canRetry = again)
        menu = null
        cancelUpNext()
        app.platform.report("Playback of \"$title\" failed: ${state.failure ?: PlaybackFailure.UNKNOWN} (${state.error ?: "no detail"})")
        // The library may still describe a file that is gone, or a source that is away; checking the source
        // and rescanning it brings that up to date.
        if (again) sourceId?.let(app::checkSource)
    }

    private fun onEnded() {
        menu = null
        val following = next
        if (following != null && !app.playsNextEpisode) {
            upNext = UpNext(following, 0, 0, asks = true, offered = true)
            return
        }
        when (val decision = autoplay.onEnded(hasNext = following != null)) {
            is AutoplayPolicy.Decision.Countdown -> {
                upNext = UpNext(following!!, decision.countdownMs, decision.countdownMs, asks = false)
                countdown = scope.launch {
                    var remaining = decision.countdownMs
                    while (remaining > 0) {
                        delay(COUNTDOWN_TICK_MS)
                        remaining -= COUNTDOWN_TICK_MS
                        upNext = upNext?.copy(remainingMs = remaining.coerceAtLeast(0))
                    }
                    playNext()
                }
            }
            AutoplayPolicy.Decision.AskStillWatching -> upNext = UpNext(following!!, 0, 0, asks = true)
            AutoplayPolicy.Decision.Stop -> close()
        }
    }

    private fun rememberVolume() {
        // What carries over is Reflux's own volume; the system's stays where it is.
        if (reachablePort() != null) return
        val current = player.state.value
        app.volume = current.volume
        app.muted = current.muted
    }

    private class Details(
        val entry: LibraryEntry?,
        val heading: Pair<String, String?>,
        val neighbours: Pair<LibraryEntry?, LibraryEntry?>,
        val seasons: List<EpisodeSeason>,
    )

    internal companion object {
        private const val VOLUME_STEP = PlaybackController.VOLUME_STEP

        /** How long what a jump moved by stays on the timeline, and within which another one adds to it. */
        const val SEEK_JUMP_REST_MS = 1_000L

        /** The speed while a finger is held on the picture. */
        const val BOOST_SPEED = 2.0

        /** The finger or the mouse button on the picture, among what can hold it. */
        const val POINTER = "pointer"

        /** By when an engine has reported the speed it was given. */
        private const val ENGINE_SETTLES_MS = 500L

        /** One scene where a version has no previews: the right stick still moves, by this much a step. */
        const val FALLBACK_SCENE_MS = 10_000L

        /** A scene navigation left alone this long ends without seeking. */
        const val SCRUB_IDLE_MS = 8_000L

        /** How often a held stick is looked at. */
        const val STICK_TICK_MS = 16L

        const val COUNTDOWN_TICK_MS = 250L
        /** How long the viewer is left waiting, to start or for data, before the wait is a stated failure. */
        const val PATIENCE_MS = 30_000L

        /** How long sound may be missing before it is missing, not still being set up. */
        const val SILENCE_MS = 3_000L

        /** How long after playback starts the source is asked what it did: its first report has arrived by then. */
        const val EVIDENCE_AFTER_MS = 5_000L
        val WAITING = setOf(PlayerStatus.LOADING, PlayerStatus.BUFFERING)

        /** In these there is a picture to hold for double speed. */
        val BOOSTABLE = setOf(PlayerStatus.PLAYING, PlayerStatus.PAUSED, PlayerStatus.BUFFERING)

        /** After a failure the player has one or two things left to do: every "go on" takes the first, back the way back. */
        val LEAVING = setOf(SemanticAction.BACK, SemanticAction.SELECT, SemanticAction.PLAY_PAUSE)
    }
}

/** The player headline for a work: title, and a second line for episodes and dated movies. */
internal fun Library.heading(item: MediaItem): Pair<String, String?> = when (item) {
    is Episode -> {
        val show = item(item.showId)?.title ?: item.title
        show to listOfNotNull(Formatting.episodeNumber(item), item.episodeTitle).joinToString(" · ")
    }
    else -> item.title to Formatting.year(item)?.toString()
}

/** A season of the show playing, as the episode browser lists it. */
internal data class EpisodeSeason(val title: String, val episodes: List<LibraryEntry>)

/** The seasons of [item]'s show that have episodes in [scope], in the library's order (specials included), for the episode browser. */
internal fun Library.episodeSeasons(item: MediaItem, scope: LibraryScope = LibraryScope.Unified): List<EpisodeSeason> {
    val episode = item as? Episode ?: return emptyList()
    return showDetail(episode.showId, scope)?.seasons.orEmpty().filter { it.episodes.isNotEmpty() }.map { EpisodeSeason(it.season.title, it.episodes) }
}

/** The line of the Advanced list that leads to the playback report (RC 1 Part 2, B). */
const val PLAYBACK_DETAILS = "Playback details"

/** The last line of the Subtitles list, which leads to how they look (RC 1 Part 2, J). */
const val SUBTITLE_APPEARANCE = "Subtitle appearance"

/** The picture lines that are colour controls. */
private val COLOUR_LINES = setOf(PictureLine.BRIGHTNESS, PictureLine.CONTRAST, PictureLine.SATURATION, PictureLine.GAMMA)

/** The text colours offered, and the backgrounds (none first). */
private val TEXT_COLOURS = listOf(SubtitleColor.WHITE, SubtitleColor.YELLOW, SubtitleColor.CYAN, SubtitleColor.GREEN)
private val BACKGROUNDS = listOf(null, SubtitleColor.BLACK, SubtitleColor.GREY)

/** The episodes before and after [item] in viewing order, in [scope]; specials are not part of the sequence. */
internal fun Library.neighbours(item: MediaItem, scope: LibraryScope = LibraryScope.Unified): Pair<LibraryEntry?, LibraryEntry?> {
    val episode = item as? Episode ?: return null to null
    val episodes = showDetail(episode.showId, scope)?.seasons.orEmpty().filter { it.season.number != 0 }.flatMap { it.episodes }
    val index = episodes.indexOfFirst { it.item.id == episode.id }
    if (index < 0) return null to null
    return episodes.getOrNull(index - 1) to episodes.getOrNull(index + 1)
}

/**
 * Moves watch reports off the UI thread while keeping their order, so a progress write can never land
 * after the final "stopped" write.
 */
internal class SerialWatchReporter(
    private val delegate: WatchReporter,
    private val scope: CoroutineScope,
    dispatcher: CoroutineDispatcher,
) : WatchReporter {
    private val serial = dispatcher.limitedParallelism(1)

    override fun progress(itemId: MediaId, positionMs: Long, durationMs: Long?) {
        scope.launch(serial) { delegate.progress(itemId, positionMs, durationMs) }
    }

    override fun stopped(itemId: MediaId, positionMs: Long, durationMs: Long?) {
        scope.launch(serial) { delegate.stopped(itemId, positionMs, durationMs) }
    }

    /** Suspends until every report so far has been written. */
    suspend fun flush() = withContext(serial) {}
}
