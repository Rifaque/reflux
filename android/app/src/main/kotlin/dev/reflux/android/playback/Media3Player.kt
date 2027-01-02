@file:androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class, androidx.media3.common.util.ExperimentalApi::class)

package dev.reflux.android.playback

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.view.SurfaceView
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Format
import androidx.media3.common.ForwardingPlayer
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.Metadata
import androidx.media3.common.PlaybackException
import androidx.media3.exoplayer.hls.SampleQueueMappingException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Timeline
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.text.Cue
import androidx.media3.common.text.CueGroup
import androidx.media3.datasource.DataSourceException
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlaybackException
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.analytics.AnalyticsListener
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.source.MergingMediaSource
import androidx.media3.exoplayer.source.ProgressiveMediaSource
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.metadata.Chapter as MediaChapter
import androidx.media3.session.MediaSession
import dev.reflux.core.net.Redaction
import dev.reflux.core.playback.Chapter
import dev.reflux.core.playback.DecoderInUse
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.Player
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.PlayerTrack
import dev.reflux.core.playback.PictureAbilities
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.TrackType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import androidx.media3.common.Player as EnginePlayer

/**
 * Reflux's [Player] contract on AndroidX Media3 (ExoPlayer): MediaCodec decoding, in hardware where the
 * device has it, rendered straight to a [SurfaceView].
 *
 * The engine lives on the main thread. Commands may come from anywhere and return at once; their effect
 * shows in [state]. Subtitles are delivered as [cues] for the shell to draw, since Reflux brings its own
 * player interface rather than the engine's.
 *
 * While something is loaded the engine is also the device's media session, which is how the system's own
 * controls reach it: headset and Bluetooth buttons, and the buttons of a picture-in-picture window. They
 * act on this same engine, so there is one playback state however it is controlled. Next and previous
 * are not the engine's to decide (it holds one item) and go to [onSkip]. Out of sight ([standBy] until
 * [wake]) nothing starts playback: Reflux does not play in the background ([SystemControls]).
 */
class Media3Player(context: Context, override val capabilities: DeviceCapabilities) : Player {
    private val application = context.applicationContext
    private val main = Handler(Looper.getMainLooper())
    private val mutableState = MutableStateFlow(PlayerState())
    override val state: StateFlow<PlayerState> = mutableState.asStateFlow()

    private val mutableCues = MutableStateFlow<List<Cue>>(emptyList())

    /** The subtitle lines and images to show right now. */
    val cues: StateFlow<List<Cue>> = mutableCues.asStateFlow()

    private val mutableClearance = MutableStateFlow(0f)

    /** The bottom share of the window (0–1) that subtitle text keeps above, while the controls show there. */
    val subtitleClearance: StateFlow<Float> = mutableClearance.asStateFlow()

    override fun setSubtitleClearance(fraction: Float) {
        mutableClearance.value = fraction.coerceIn(0f, 1f)
    }

    private val mutableStyle = MutableStateFlow(dev.reflux.core.playback.SubtitleStyle.DEFAULT)

    /** How the profile likes subtitles to look (RC 1 Part 2, J); drawn by the player's subtitle layer. */
    val subtitleStyle: StateFlow<dev.reflux.core.playback.SubtitleStyle> = mutableStyle.asStateFlow()

    override fun setSubtitleStyle(style: dev.reflux.core.playback.SubtitleStyle) {
        mutableStyle.value = style.normalized()
    }

    /** Media3 gives every text track as plain cues, which Reflux draws: a styled track's own look is not kept, and the style applies. */
    override val keepsStyledSubtitles: Boolean get() = false

    private val mutableAspect = MutableStateFlow<Float?>(null)

    /** The shape of the picture (width over height) once known. The surface is laid out to it; the engine fills whatever it is given. */
    val videoAspect: StateFlow<Float?> = mutableAspect.asStateFlow()

    private val mutablePicture = MutableStateFlow(PictureAdjust.DEFAULT)

    /** The viewer's aspect and zoom (PLAY-09), which the shell applies to the box and the surface it lays out. */
    val pictureAdjust: StateFlow<PictureAdjust> = mutablePicture.asStateFlow()

    /** Aspect and zoom only: the surface is the decoder's own, and colour is not something it can be asked for without a cost nobody has measured. */
    override val pictureAbilities: PictureAbilities = PictureAbilities(aspectAndZoom = true)

    override fun setPicture(adjust: PictureAdjust) {
        mutablePicture.value = adjust.normalized().copy(brightness = 0, contrast = 0, saturation = 0, gamma = 0, deinterlace = false)
    }

    private val mutableVideoSize = MutableStateFlow<Pair<Int, Int>?>(null)

    /** The picture's size in pixels once known: the buffer the shell gives the surface, so that moving it never reallocates one. */
    val videoSize: StateFlow<Pair<Int, Int>?> = mutableVideoSize.asStateFlow()

    /** Called for the system's next (true) and previous (false) controls. Set by the shell. */
    @Volatile
    var onSkip: ((forward: Boolean) -> Unit)? = null

    /**
     * How the video decoder has been used, for proving that moving the picture between presentations does not disturb it
     * (docs/product/PLAYBACK.md, section 18): decoders started, times video was switched off, and frames dropped. Read on any thread.
     */
    @Volatile
    var decoderStarts = 0
        private set

    @Volatile
    var videoDisabled = 0
        private set

    @Volatile
    var framesDropped = 0L
        private set

    /** Why playback is paused, while it is: asked for, or the system's doing (another application took the sound, the output went). */
    @Volatile
    var pausedBy: String? = null
        private set

    init {
        open.incrementAndGet()
    }

    private var session: MediaSession? = null
    private var engine: ExoPlayer? = null
    private var surface: SurfaceView? = null
    private var videoDecoder: DecoderInUse? = null
    private var audioDecoder: DecoderInUse? = null
    private var started = false
    private var closed = false

    /** Whether the engine let go of its decoders while the app is out of sight ([standBy]). */
    private var standingBy = false

    /** Whether the app is out of sight, from [standBy] to [wake], decoders or not. */
    @Volatile
    private var outOfSight = false
    private var volume = 100
    private var muted = false

    /** The picture decoders that failed with what is loaded ([giveUpOnDecoder]); the engine is not offered them again until the next load. */
    private val refusedDecoders = java.util.concurrent.CopyOnWriteArraySet<String>()
    private val pictureWatch = PictureWatch()

    /** Whether losing the sound output is a reason to pause: headphones pulled out, not a television's sound set up again (B-251). */
    private val outputs = SoundOutputs(application, main) { pauses -> engine?.setHandleAudioBecomingNoisy(pauses) }

    /** Passes left to give the engine while it is paused, after something changed what it should show ([showWhilePaused]). */
    private var pausedPasses = 0
    private val pausedPass = object : Runnable {
        override fun run() {
            val player = engine ?: return
            if (closed || player.playWhenReady || pausedPasses-- <= 0) return
            // Handling any message ends in a pass over the renderers (ExoPlayerImplInternal, "The message may have caused something to change").
            player.createMessage { _, _ -> }.send()
            main.postDelayed(this, PAUSED_PASS_MS)
        }
    }

    private val ticker = object : Runnable {
        override fun run() {
            watchPicture()
            publish()
            main.postDelayed(this, POSITION_INTERVAL_MS)
        }
    }

    private val listener = object : EnginePlayer.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            if (playbackState == EnginePlayer.STATE_READY) started = true
            // Prepared again, by Reflux or by the system's controls: the engine is itself once more.
            if (playbackState != EnginePlayer.STATE_IDLE) standingBy = false
            publish()
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            pausedBy = if (playWhenReady) null else pauseReason(reason)
            // Nobody pressed Pause: the device's log says who did, since the state alone looks like a viewer's pause.
            if (!playWhenReady && reason != EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST) android.util.Log.i(TAG, "paused by the system: $pausedBy")
            publish()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) = publish()
        override fun onTracksChanged(tracks: Tracks) {
            noteLineInFile()
            val undecodable = undecodableVideo(tracks)
            if (undecodable.isNotEmpty()) {
                // Media3 would play the sound on over a black picture. Said first: [publish] keeps an error until the next load.
                mutableState.update {
                    it.copy(
                        status = PlayerStatus.ERROR, failure = PlaybackFailure.UNSUPPORTED, error = "no decoder for the video: ${undecodable.joinToString(" ")}",
                        unsupportedVideoCodecs = undecodable,
                    )
                }
                engine?.stop()
                return
            }
            // The picture's shape is in the track itself, before a single frame has been drawn.
            tracks.groups.firstOrNull { it.type == C.TRACK_TYPE_VIDEO && it.isSelected }?.let { group ->
                val format = (0 until group.length).firstOrNull(group::isTrackSelected)?.let(group::getTrackFormat)
                // Only until the decoder has said what it draws: the tracks are told again whenever one is chosen, and a
                // track's size is the file's, before its rotation (B2-012: a turned film fell into the shape it is stored in).
                if (format != null && format.width > 0 && format.height > 0 && mutableVideoSize.value == null) {
                    val stored = format.width * format.pixelWidthHeightRatio / format.height
                    mutableAspect.value = if (format.rotationDegrees % 180 == 0) stored else 1 / stored
                }
            }
            publish()
        }
        override fun onPlaybackParametersChanged(playbackParameters: PlaybackParameters) = publish()
        override fun onPositionDiscontinuity(oldPosition: EnginePlayer.PositionInfo, newPosition: EnginePlayer.PositionInfo, reason: Int) {
            moves++
            publish()
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            if (videoSize.width > 0 && videoSize.height > 0) {
                mutableAspect.value = videoSize.width * videoSize.pixelWidthHeightRatio / videoSize.height
                mutableVideoSize.value = videoSize.width to videoSize.height
            }
        }

        override fun onCues(cueGroup: CueGroup) {
            mutableCues.value = cueGroup.cues
            lineHeard(cueGroup.cues.isNotEmpty())
        }

        override fun onRenderedFirstFrame() = publish()

        override fun onPlayerError(error: PlaybackException) {
            if (pictureDecoderFailed(error) && giveUpOnDecoder(error.errorCodeName)) return
            mutableState.update {
                // An engine's message can quote the address it failed on, and a server's stream has its key in it.
                val failure = failureOf(error.cause, error.errorCode)
                val picture = (error as? ExoPlaybackException)?.rendererFormat?.sampleMimeType?.takeIf { mime -> failure == PlaybackFailure.UNSUPPORTED && MimeTypes.isVideo(mime) }
                it.copy(status = PlayerStatus.ERROR, failure = failure, unsupportedVideoCodecs = listOfNotNull(picture), error = Redaction.redact("${error.errorCodeName}: ${error.message.orEmpty()}"))
            }
        }
    }

    /** Shows the video on [view]; null detaches it. Safe to call before the first load. */
    fun attach(view: SurfaceView?) = onMain {
        surface = view
        engine?.setVideoSurfaceView(view)
    }

    private var pacesDisplay = true

    /**
     * Whether the display may be asked to run at a pace that suits the film's. Android then holds the whole of an application that asks to
     * that pace, not only the picture: with a film of 24 frames a second the mini-player and the page beside it moved 24 times a second (B-370).
     */
    fun pacesDisplay(paces: Boolean) = onMain {
        if (paces == pacesDisplay) return@onMain
        pacesDisplay = paces
        engine?.let(::pace)
    }

    private fun pace(player: ExoPlayer) {
        player.setVideoChangeFrameRateStrategy(if (pacesDisplay) C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_ONLY_IF_SEAMLESS else C.VIDEO_CHANGE_FRAME_RATE_STRATEGY_OFF)
        // Turned off, the engine asks for nothing more and leaves what it asked for where it is.
        if (!pacesDisplay && android.os.Build.VERSION.SDK_INT >= 30) surface?.holder?.surface?.takeIf { it.isValid }?.setFrameRate(0f, android.view.Surface.FRAME_RATE_COMPATIBILITY_DEFAULT)
    }

    override fun load(request: PlaybackRequest) {
        // Whoever asked sees at once that something is loading, whichever thread they are on.
        mutableState.update { PlayerState(status = PlayerStatus.LOADING, volume = it.volume, muted = it.muted, speed = it.speed) }
        onMain { open(request) }
    }

    private fun open(request: PlaybackRequest) {
        if (closed) return
        val player = engine ?: create().also { engine = it }
        started = false
        videoDecoder = null
        audioDecoder = null
        refusedDecoders.clear()
        pictureWatch.reset()
        // What the last plan turned off is not this one's.
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO).setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, false).build()
        mutableCues.value = emptyList()
        mutableAspect.value = null
        mutableVideoSize.value = null

        // A PGS file is read beside the media by Reflux's own extractor; everything else is side-loaded as it was.
        val (sup, sideLoaded) = request.subtitles.withIndex().partition { subtitleMimeType(it.value.target.uri) == SupExtractor.MIME }
        val item = MediaItem.Builder()
            .setUri(request.target.uri)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(request.title).build())
            .setSubtitleConfigurations(
                sideLoaded.map { (index, subtitle) ->
                    MediaItem.SubtitleConfiguration.Builder(android.net.Uri.parse(subtitle.target.uri))
                        .setId("external-$index")
                        .setMimeType(subtitleMimeType(subtitle.target.uri))
                        .setLanguage(subtitle.language)
                        .setSelectionFlags(if (subtitle.forced) C.SELECTION_FLAG_FORCED else 0)
                        .setRoleFlags(if (subtitle.hearingImpaired) C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND else 0)
                        .build()
                },
            )
            .build()
        // A source's own headers (a server's token) travel with every request for this item.
        val http = DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true).setDefaultRequestProperties(request.target.headers)
        // Side-loaded subtitle files are decoded whole by the text renderer ([SubtitleRenderers]), not cut into
        // samples while extracting: cut up, a line already showing where a seek lands was never drawn (M7, Phone 2a).
        val local = android.net.Uri.parse(request.target.uri).scheme.let { it == null || it == "file" || it == "content" }
        val bandwidth = androidx.media3.exoplayer.upstream.DefaultBandwidthMeter.getSingletonInstance(application)
        lineInFile = false
        val extractors = LinesInProgress(androidx.media3.extractor.DefaultExtractorsFactory(), { lineInFile }) { LinesInProgress.budgetBytes(bandwidth.bitrateEstimate, local) }
        val media = DefaultMediaSourceFactory(DefaultDataSource.Factory(application, http), extractors)
            .experimentalParseSubtitlesDuringExtraction(false)
            .createMediaSource(item)
        val pgs = sup.map { (index, subtitle) ->
            val files = DefaultDataSource.Factory(
                application, DefaultHttpDataSource.Factory().setAllowCrossProtocolRedirects(true).setDefaultRequestProperties(subtitle.target.headers),
            )
            val format = Format.Builder().setId("external-$index").setLanguage(subtitle.language)
                .setSelectionFlags(if (subtitle.forced) C.SELECTION_FLAG_FORCED else 0)
                .setRoleFlags(if (subtitle.hearingImpaired) C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND else 0).build()
            ProgressiveMediaSource.Factory({ OpenOnRead(files.createDataSource()) }, ExtractorsFactory { arrayOf(SupExtractor(format)) })
                .createMediaSource(MediaItem.fromUri(subtitle.target.uri))
        }
        val source = if (pgs.isEmpty()) media else MergingMediaSource(media, *pgs.toTypedArray())
        val start = request.startPositionMs
        if (start != null && start > 0) player.setMediaSource(source, start) else player.setMediaSource(source)
        player.playWhenReady = true
        player.prepare()
    }

    override fun play() = onMain {
        val player = engine ?: return@onMain
        if (outOfSight) return@onMain
        // Play at the end starts over, as on any player.
        if (player.playbackState == EnginePlayer.STATE_ENDED) player.seekTo(0)
        if (standingBy) player.prepare()
        player.play()
    }

    override fun pause() = onMain { engine?.pause() }

    /**
     * Lets go of the decoders and audio focus while the app is out of sight, keeping the work, its place, and
     * its tracks: the platform asks an application it no longer shows to release them for others (Amazon's
     * Fire TV requirements; seen held on Fire OS 8). What the player reports stays as it was meanwhile, and
     * until [wake] nothing, the system's controls included, starts playback or takes the decoders back.
     */
    fun standBy() = onMain {
        outOfSight = true
        val player = engine ?: return@onMain
        if (player.playbackState == EnginePlayer.STATE_IDLE || player.playbackState == EnginePlayer.STATE_ENDED) return@onMain
        publish()
        player.pause()
        standingBy = true
        player.stop()
    }

    /** Takes the decoders back after [standBy], when the app is seen again: the picture returns, paused where it was. */
    fun wake() = onMain {
        outOfSight = false
        if (standingBy) engine?.prepare()
    }

    override fun seekTo(positionMs: Long) = onMain {
        val player = engine ?: return@onMain
        // Media3 accepts this and then goes to the beginning: only the beginning can be asked for.
        if (positionMs > 0 && seekableOf(player) == false) return@onMain
        player.seekTo(positionMs.coerceAtLeast(0))
        showWhilePaused()
        publish()
    }

    /**
     * Paused, the engine stops working once a picture is there. The subtitle's file is read and decoded in passes of its own, so a
     * line that belongs to where the viewer went, or to the track they chose, came only with Play (B-284). It gets those passes here,
     * and [DrawsWhilePaused] draws in them.
     */
    private fun showWhilePaused() {
        main.removeCallbacks(pausedPass)
        if (engine?.playWhenReady != false) return
        pausedPasses = PAUSED_PASSES
        main.post(pausedPass)
    }

    override fun setSpeed(speed: Double) = onMain { engine?.setPlaybackSpeed(speed.toFloat()) }

    override fun setVolume(volume: Int) = onMain {
        this.volume = volume.coerceIn(0, 100)
        applyVolume()
    }

    override fun setMuted(muted: Boolean) = onMain {
        this.muted = muted
        applyVolume()
    }

    override fun selectAudio(trackId: String) = onMain { select(trackId, C.TRACK_TYPE_AUDIO) }

    override fun selectVideo(trackId: String) = onMain { select(trackId, C.TRACK_TYPE_VIDEO) }

    override fun selectNoAudio() = onMain {
        val player = engine ?: return@onMain
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_AUDIO).setTrackTypeDisabled(C.TRACK_TYPE_AUDIO, true).build()
        publish()
    }

    /** Whether the subtitles chosen are a track inside the film's own file ([LinesInProgress]). Written on the main thread, read by the engine's. */
    @Volatile
    private var lineInFile = false

    private fun noteLineInFile() {
        lineInFile = engine?.currentTracks?.groups.orEmpty().any { group ->
            group.type == C.TRACK_TYPE_TEXT && (0 until group.length).any { group.isTrackSelected(it) && group.getTrackFormat(it).id?.contains("external-") != true }
        }
    }

    /** Where the film was when the last subtitle line came, for the device's log only. */
    private var lastLineAtMs = 0L

    /**
     * Whether subtitles that go missing are the film's doing or Reflux's is hard to tell afterwards (B-363). The device's log has when
     * a track was chosen and every long silence that a line ended: never what a line says.
     */
    private fun lineHeard(says: Boolean) {
        if (!says) return
        val now = engine?.currentPosition ?: return
        if (now - lastLineAtMs >= LONG_WITHOUT_LINES_MS) android.util.Log.i(TAG, "subtitles: a line at $now ms, the one before at $lastLineAtMs ms")
        lastLineAtMs = now
    }

    override fun selectSubtitle(trackId: String?) = onMain {
        val player = engine ?: return@onMain
        android.util.Log.i(TAG, "subtitles: ${trackId ?: "off"} chosen at ${player.currentPosition} ms, the last line at $lastLineAtMs ms")
        if (trackId == null) {
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
                .clearOverridesOfType(C.TRACK_TYPE_TEXT).setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true).build()
            mutableCues.value = emptyList()
        } else {
            // Before it is chosen: choosing it makes the engine read again from here, and the line now being said is wanted too.
            lineInFile = true
            select(trackId, C.TRACK_TYPE_TEXT)
            showWhilePaused()
        }
        publish()
    }

    override fun stop() = onMain {
        engine?.stop()
        engine?.clearMediaItems()
        mutableCues.value = emptyList()
        mutableState.update { PlayerState(volume = it.volume, muted = it.muted) }
    }

    override fun close() = onMain {
        if (closed) return@onMain
        closed = true
        open.decrementAndGet()
        main.removeCallbacks(ticker)
        main.removeCallbacks(pausedPass)
        outputs.close()
        session?.release()
        session = null
        engine?.let {
            it.removeListener(listener)
            it.setVideoSurfaceView(null)
            it.release()
        }
        engine = null
        surface = null
        mutableCues.value = emptyList()
    }

    /**
     * A decoder can take a film and then give back no picture and no error, and the engine would wait on it for minutes
     * (B-274: H.264 in ten bits on a decoder made for eight). With the film there to be decoded, that is a decoder that failed.
     */
    private fun watchPicture() {
        val player = engine ?: return
        val counters = player.videoDecoderCounters?.also { it.ensureUpdated() }
        val waiting = !closed && !standingBy && !outOfSight && videoDecoder != null && counters != null &&
            player.playbackState == EnginePlayer.STATE_BUFFERING && player.playWhenReady &&
            (player.totalBufferedDuration >= DECODABLE_MS || !player.isLoading)
        val pictures = counters?.run { renderedOutputBufferCount + skippedOutputBufferCount + droppedBufferCount } ?: 0
        if (pictureWatch.stuck(waiting, pictures, android.os.SystemClock.elapsedRealtime())) giveUpOnDecoder("no picture")
    }

    /**
     * Leaves out the picture decoder in use and lets the engine take the next one that can, a software one last, from the same place.
     * With none left the picture's track is one nothing decodes, and that is said as for any other ([undecodableVideo]).
     */
    private fun giveUpOnDecoder(why: String): Boolean {
        val player = engine ?: return false
        val name = videoDecoder?.name ?: return false
        if (closed || !refusedDecoders.add(name)) return false
        android.util.Log.w(TAG, "the picture decoder $name failed ($why): trying another")
        videoDecoder = null
        pictureWatch.reset()
        player.stop()
        player.prepare()
        return true
    }

    /** How often the place in the film was changed by anything but time: a seek, the viewer's or the system's, or another film. */
    private var moves = 0

    /** When the film last went back for sound that was lost; the oldest first. */
    private val returns = ArrayDeque<Long>()

    /**
     * The sound went to another device and what the output still held is gone (B-392): the film goes back to where the sound was. Only if nobody
     * has gone anywhere else. A seek asked for before this reaches the playback thread before the message does and has emptied [output]
     * by then; one asked for after it is seen in [moves].
     */
    private fun soundLost(output: WaitingOutput) {
        main.post {
            val player = engine ?: return@post
            val before = moves
            player.createMessage { _, _ -> if (output.waiting) main.post { returnToSound(player, output, before) } }.send()
        }
    }

    private fun returnToSound(player: ExoPlayer, output: WaitingOutput, before: Int) {
        if (closed || player !== engine || moves != before || !output.waiting) return
        val now = android.os.SystemClock.elapsedRealtime()
        while (returns.isNotEmpty() && now - returns.first() > RETURNS_WITHIN_MS) returns.removeFirst()
        // A stream that cannot seek would start over. An output that is made anew over and over would hold the film in one place.
        if (seekableOf(player) != true || returns.size >= RETURNS) return output.carryOn()
        returns.addLast(now)
        // Just before the place: asked to go to where it is, the engine does nothing.
        player.seekTo((player.currentPosition - RETURN_BEFORE_MS).coerceAtLeast(0))
    }

    private fun create(): ExoPlayer = ExoPlayer.Builder(application, SubtitleRenderers(application, refusedDecoders, ::soundLost))
        // A file on the device: Media3 loads some 30 MB and no more until one second is left. The sound output held four then (B-392), and starts again after a
        // pause only when it is full. A large film paused in between stood still for good, each waiting for the other.
        .setLoadControl(DefaultLoadControl.Builder().setBufferDurationsMsForLocalPlayback(6_000, 50_000, 1_000, 1_000).build())
        .setAudioAttributes(AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MOVIE).build(), true)
        .setHandleAudioBecomingNoisy(outputs.pausesWhenLost)
        .setSeekBackIncrementMs(10_000)
        .setSeekForwardIncrementMs(10_000)
        .build()
        .also { player ->
            player.addListener(listener)
            player.addAnalyticsListener(object : AnalyticsListener {
                override fun onVideoDecoderInitialized(eventTime: AnalyticsListener.EventTime, decoderName: String, initializedTimestampMs: Long, initializationDurationMs: Long) {
                    videoDecoder = DecoderInUse(decoderName, AndroidCapabilities.isHardware(decoderName))
                    decoderStarts++
                    publish()
                }

                override fun onAudioDecoderInitialized(eventTime: AnalyticsListener.EventTime, decoderName: String, initializedTimestampMs: Long, initializationDurationMs: Long) {
                    // FFmpeg's decoder is not in the platform's list: it is software, by what it is.
                    audioDecoder = DecoderInUse(decoderName, if (decoderName.startsWith("ffmpeg", ignoreCase = true)) false else AndroidCapabilities.isHardware(decoderName))
                    publish()
                }

                override fun onVideoDisabled(eventTime: AnalyticsListener.EventTime, decoderCounters: androidx.media3.exoplayer.DecoderCounters) {
                    videoDisabled++
                }

                override fun onDroppedVideoFrames(eventTime: AnalyticsListener.EventTime, droppedFrames: Int, elapsedMs: Long) {
                    framesDropped += droppedFrames
                }
            })
            player.setVideoSurfaceView(surface)
            if (!pacesDisplay) pace(player)
            player.volume = if (muted) 0f else volume / 100f
            main.post(ticker)
            val controls = SystemControls(player, inSight = { !outOfSight }, onSkip = { forward -> onSkip?.invoke(forward) })
            session = runCatching { MediaSession.Builder(application, controls).setId("reflux-${System.identityHashCode(this)}").build() }.getOrNull()
        }

    private fun applyVolume() {
        engine?.volume = if (muted) 0f else volume / 100f
        mutableState.update { it.copy(volume = volume, muted = muted) }
    }

    private fun select(trackId: String, type: Int) {
        val player = engine ?: return
        val (groupIndex, trackIndex) = trackId.split(':').drop(1).mapNotNull(String::toIntOrNull).takeIf { it.size == 2 } ?: return
        val group = player.currentTracks.groups.getOrNull(groupIndex)?.takeIf { it.type == type } ?: return
        player.trackSelectionParameters = player.trackSelectionParameters.buildUpon()
            .setTrackTypeDisabled(type, false)
            .setOverrideForType(TrackSelectionOverride(group.mediaTrackGroup, trackIndex))
            .build()
    }

    /** Reads the engine's state into [state]. An error stays until the next load. */
    private fun publish() {
        val player = engine ?: return
        if (closed || standingBy) return
        mutableState.update { previous ->
            if (previous.status == PlayerStatus.ERROR || previous.status == PlayerStatus.IDLE) return@update previous
            val duration = player.duration.takeIf { it != C.TIME_UNSET && it > 0 }
            val status = when (player.playbackState) {
                EnginePlayer.STATE_ENDED -> PlayerStatus.ENDED
                EnginePlayer.STATE_READY -> if (player.playWhenReady) PlayerStatus.PLAYING else PlayerStatus.PAUSED
                EnginePlayer.STATE_BUFFERING -> when {
                    !started -> PlayerStatus.LOADING
                    player.playWhenReady -> PlayerStatus.BUFFERING
                    else -> PlayerStatus.PAUSED
                }
                else -> previous.status
            }
            val tracks = tracksOf(player.currentTracks)
            previous.copy(
                status = status,
                positionMs = if (status == PlayerStatus.ENDED) duration ?: previous.positionMs else player.currentPosition.coerceAtLeast(0),
                durationMs = duration ?: previous.durationMs,
                speed = player.playbackParameters.speed.toDouble(),
                tracks = tracks.map { it.first },
                unsupportedAudioCodecs = unsupportedAudio(player.currentTracks),
                videoDecoder = videoDecoder,
                audioDecoder = audioDecoder,
                selectedAudioId = tracks.firstOrNull { it.second && it.first.type == TrackType.AUDIO }?.first?.id,
                selectedSubtitleId = tracks.firstOrNull { it.second && it.first.type == TrackType.SUBTITLE }?.first?.id,
                selectedVideoId = tracks.firstOrNull { it.second && it.first.type == TrackType.VIDEO }?.first?.id,
                seekable = seekableOf(player),
                chapters = chaptersOf(entriesOf(player.currentTracks)),
            )
        }
    }

    private fun seekableOf(player: ExoPlayer): Boolean? {
        val timeline = player.currentTimeline
        if (timeline.isEmpty) return null
        val window = timeline.getWindow(player.currentMediaItemIndex, Timeline.Window())
        return seekableOf(window.isPlaceholder, window.isSeekable)
    }

    /** Every audio and subtitle track with whether it is the one playing. */
    private fun tracksOf(tracks: Tracks): List<Pair<PlayerTrack, Boolean>> {
        val counted = HashMap<TrackType, Int>()
        return tracks.groups.flatMapIndexed { groupIndex, group -> tracksOf(group, groupIndex, counted) }
    }

    private fun tracksOf(group: Tracks.Group, groupIndex: Int, counted: MutableMap<TrackType, Int>): List<Pair<PlayerTrack, Boolean>> {
        val type = when (group.type) {
            C.TRACK_TYPE_AUDIO -> TrackType.AUDIO
            C.TRACK_TYPE_TEXT -> TrackType.SUBTITLE
            C.TRACK_TYPE_VIDEO -> TrackType.VIDEO
            else -> return emptyList()
        }
        // Counted before any is left out: a track's place in the file is the same whether this device can play it.
        val positions = (0 until group.length).associateWith { trackIndex ->
            val attachment = group.getTrackFormat(trackIndex).id?.substringAfter("external-", "")?.toIntOrNull()
            attachment ?: (counted[type] ?: 0).also { counted[type] = it + 1 }
        }
        // A track in use is listed whatever its support: the engine may choose one past what the device declares.
        return (0 until group.length).filter { group.isTrackSupported(it) || type == TrackType.SUBTITLE || group.isTrackSelected(it) }.map { trackIndex ->
            val format = group.getTrackFormat(trackIndex)
            PlayerTrack(
                id = "${when (type) { TrackType.AUDIO -> "a"; TrackType.VIDEO -> "v"; else -> "s" }}:$groupIndex:$trackIndex",
                type = type,
                language = format.language?.takeIf { it != "und" },
                title = format.label,
                codec = format.sampleMimeType ?: format.codecs,
                channels = format.channelCount.takeIf { it > 0 },
                default = format.selectionFlags and C.SELECTION_FLAG_DEFAULT != 0,
                forced = format.selectionFlags and C.SELECTION_FLAG_FORCED != 0,
                hearingImpaired = format.roleFlags and (C.ROLE_FLAG_DESCRIBES_MUSIC_AND_SOUND or C.ROLE_FLAG_CAPTION) != 0,
                external = format.id?.contains("external-") == true,
                position = positions[trackIndex],
            ) to group.isTrackSelected(trackIndex)
        }
    }

    private fun onMain(action: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) action() else main.post(action)
    }

    companion object {
        /** How many engines are alive (made and not closed): one while something plays, none otherwise. A leak shows here. */
        internal val open = java.util.concurrent.atomic.AtomicInteger(0)

        /**
         * What every track's format says about the file, from the container's own metadata: Media3 reads chapters out of
         * Matroska and WebM, and out of MP4's `chpl` and QuickTime chapter tracks, and says nothing for formats it does not
         * (a server's converted HLS stream among them). Nothing here parses a file.
         */
        internal fun entriesOf(tracks: Tracks): List<Metadata.Entry> = tracks.groups.flatMap { group ->
            (0 until group.length).flatMap { index ->
                val metadata = group.getTrackFormat(index).metadata
                if (metadata == null) emptyList() else (0 until metadata.length()).map(metadata::get)
            }
        }

        /** The chapters among [entries], in order of their start: hidden ones left out, one to a start, titles as the file has them. */
        internal fun chaptersOf(entries: List<Metadata.Entry>): List<Chapter> = entries.filterIsInstance<MediaChapter>()
            .filter { !it.isHidden && it.startTimeMs >= 0 }
            .sortedBy { it.startTimeMs }
            .distinctBy { it.startTimeMs }
            .map { Chapter(it.title?.value?.takeIf { title -> title.isNotBlank() }, it.startTimeMs) }

        private const val POSITION_INTERVAL_MS = 500L

        /** Three seconds of passes: a subtitle file on a share is read in them, and a line in a local one is there in the first few. */
        private const val PAUSED_PASS_MS = 50L
        private const val PAUSED_PASSES = 60

        /** Going back for lost sound: how far before the place it had reached, and how often within how long. */
        private const val RETURN_BEFORE_MS = 50L
        private const val RETURNS = 8
        private const val RETURNS_WITHIN_MS = 20_000L

        /** This much of the film read and waiting is enough for a decoder to give a picture from. */
        private const val DECODABLE_MS = 2_000L

        /** The picture's decoder failed on what it was given; not one the system took back for another application. */
        private fun pictureDecoderFailed(error: PlaybackException): Boolean =
            (error as? ExoPlaybackException)?.rendererFormat?.sampleMimeType?.let(MimeTypes::isVideo) == true && decoderFailed(error.errorCode)

        internal fun decoderFailed(errorCode: Int): Boolean = errorCode in setOf(
            PlaybackException.ERROR_CODE_DECODER_INIT_FAILED, PlaybackException.ERROR_CODE_DECODING_FAILED,
            PlaybackException.ERROR_CODE_DECODING_FORMAT_EXCEEDS_CAPABILITIES, PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
        )
        private const val TAG = "RefluxPlayer"

        /** Longer than most quiet scenes. */
        private const val LONG_WITHOUT_LINES_MS = 120_000L

        internal fun pauseReason(reason: Int): String = when (reason) {
            EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_USER_REQUEST -> "asked"
            EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_FOCUS_LOSS -> "audio focus lost"
            EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_AUDIO_BECOMING_NOISY -> "audio output removed"
            EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_REMOTE -> "another device"
            EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_END_OF_MEDIA_ITEM -> "end of the item"
            EnginePlayer.PLAY_WHEN_READY_CHANGE_REASON_SUPPRESSED_TOO_LONG -> "held back too long"
            else -> "reason $reason"
        }

        /**
         * Media3's own answer. While it prepares, its window is a stand-in that says not seekable about media it has
         * not read, and that is not an answer. A Matroska file whose first SeekHead only points at a second one really
         * is not seekable here: its extractor does not follow the chain to the cues (docs/product/PLAYBACK.md, section 15).
         */
        internal fun seekableOf(placeholder: Boolean, seekable: Boolean): Boolean? = if (placeholder) null else seekable

        /**
         * A stream that is not what its playlist declared arrives as an I/O error, though everything was reached. Seen
         * on a real server whose stored tracks had drifted from the file: the playlist promised audio, the segments
         * had none. Nothing here says why, and it does not mean the file is gone.
         */
        fun failureOf(cause: Throwable?, errorCode: Int): PlaybackFailure {
            val causes = generateSequence(cause) { it.cause }
            return when {
                causes.any { it is SampleQueueMappingException } -> PlaybackFailure.UNKNOWN
                // The extractor asked for more of the film and the file had ended: everything was reached, and it is cut short (B-285).
                errorCode == PlaybackException.ERROR_CODE_IO_UNSPECIFIED && causes.any { it is java.io.EOFException } -> PlaybackFailure.INCOMPLETE
                // The film's own index points past the file's end; a server says the same with 416.
                causes.any { it is DataSourceException && it.reason == PlaybackException.ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE } -> PlaybackFailure.INCOMPLETE
                else -> failureOf(errorCode)
            }
        }

        /**
         * Says what went wrong in the player's terms, from the engine's error code ([PlaybackException]).
         * Its own read timeout on a source that went silent is an I/O error: the source is unreachable, which
         * the shared player states as the source having stopped once playback had begun.
         */
        fun failureOf(errorCode: Int): PlaybackFailure = when (errorCode) {
            in 2000..2999 -> PlaybackFailure.UNREACHABLE
            in 3000..4999 -> PlaybackFailure.UNSUPPORTED
            in 5000..5999 -> PlaybackFailure.OUTPUT
            else -> PlaybackFailure.UNKNOWN
        }

        /** The codecs of the audio tracks no renderer can take. Media3 leaves them unselected and plays on in silence. */
        fun unsupportedAudio(tracks: Tracks): List<String> = tracks.groups.filter { it.type == C.TRACK_TYPE_AUDIO }.flatMap { group ->
            (0 until group.length).filter { !group.isTrackSupported(it, true) }.map { group.getTrackFormat(it).sampleMimeType ?: "unknown" }
        }

        /**
         * The codecs of the picture, where no decoder here takes any of its tracks; empty otherwise. Media3's extractors leave out a
         * track in a codec they have no name for (ProRes, FFV1), so sound without any picture track is such a file too: "unknown".
         */
        fun undecodableVideo(tracks: Tracks): List<String> = undecodableVideo(
            video = tracks.groups.filter { it.type == C.TRACK_TYPE_VIDEO }
                .flatMap { group -> (0 until group.length).map { group.getTrackFormat(it).sampleMimeType to group.isTrackSupported(it, true) } },
            hasSound = tracks.groups.any { it.type == C.TRACK_TYPE_AUDIO },
        )

        /** [video] is each picture track's codec, and whether a decoder here takes it, or may ([C.FORMAT_EXCEEDS_CAPABILITIES]). */
        fun undecodableVideo(video: List<Pair<String?, Boolean>>, hasSound: Boolean): List<String> = when {
            video.isEmpty() -> if (hasSound) listOf("unknown") else emptyList()
            video.any { (_, supported) -> supported } -> emptyList()
            else -> video.map { (codec, _) -> codec ?: "unknown" }.distinct()
        }

        fun subtitleMimeType(uri: String): String = when (uri.substringBefore('?').substringAfterLast('.').lowercase()) {
            "srt" -> MimeTypes.APPLICATION_SUBRIP
            "ass", "ssa" -> MimeTypes.TEXT_SSA
            "vtt" -> MimeTypes.TEXT_VTT
            "ttml", "dfxp", "xml" -> MimeTypes.APPLICATION_TTML
            "sup", "pgssub", "pgs" -> SupExtractor.MIME
            else -> MimeTypes.APPLICATION_SUBRIP
        }
    }
}

/** Says when a decoder has had what it needs for [PATIENCE_MS] and given back nothing: slow decoding gives pictures, if few. */
internal class PictureWatch {
    private var since: Long? = null
    private var pictures = 0

    fun reset() {
        since = null
    }

    /** [waiting]: the film is there, and the engine waits for its picture. [pictures]: how many the decoder has given, drawn or not. */
    fun stuck(waiting: Boolean, pictures: Int, now: Long): Boolean {
        val start = since
        if (!waiting || start == null || pictures != this.pictures) {
            since = if (waiting) now else null
            this.pictures = pictures
            return false
        }
        return now - start >= PATIENCE_MS
    }

    companion object {
        const val PATIENCE_MS = 10_000L
    }
}

/**
 * The engine as the system's controls see it (headset and Bluetooth buttons, a remote's media keys, a
 * picture-in-picture window): everything is the engine's, except moving between works, which goes to
 * [onSkip]. While the app is out of sight ([inSight] false) they may pause and stop, and nothing else:
 * Reflux does not play in the background, so a Play arriving then neither resumes the work nor prepares
 * the engine again (which would take back a decoder and audio focus), and does not seek or move to another
 * work (DECISIONS.md, 2026-10-18, "Out of sight, Play is not obeyed").
 */
internal class SystemControls(
    player: EnginePlayer,
    private val inSight: () -> Boolean,
    private val onSkip: (forward: Boolean) -> Unit,
) : ForwardingPlayer(player) {
    private val skipping = intArrayOf(
        EnginePlayer.COMMAND_SEEK_TO_NEXT, EnginePlayer.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM,
        EnginePlayer.COMMAND_SEEK_TO_PREVIOUS, EnginePlayer.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM,
    )

    override fun getAvailableCommands(): EnginePlayer.Commands = super.getAvailableCommands().buildUpon().addAll(*skipping).build()
    override fun isCommandAvailable(command: Int): Boolean = command in skipping || super.isCommandAvailable(command)

    override fun play() = whenSeen { super.play() }
    override fun prepare() = whenSeen { super.prepare() }
    override fun setPlayWhenReady(playWhenReady: Boolean) = if (playWhenReady) whenSeen { super.setPlayWhenReady(true) } else super.setPlayWhenReady(false)
    override fun seekToDefaultPosition() = whenSeen { super.seekToDefaultPosition() }
    override fun seekToDefaultPosition(mediaItemIndex: Int) = whenSeen { super.seekToDefaultPosition(mediaItemIndex) }
    override fun seekTo(positionMs: Long) = whenSeen { super.seekTo(positionMs) }
    override fun seekTo(mediaItemIndex: Int, positionMs: Long) = whenSeen { super.seekTo(mediaItemIndex, positionMs) }
    override fun seekBack() = whenSeen { super.seekBack() }
    override fun seekForward() = whenSeen { super.seekForward() }
    override fun seekToNext() = whenSeen { onSkip(true) }
    override fun seekToNextMediaItem() = whenSeen { onSkip(true) }
    override fun seekToPrevious() = whenSeen { onSkip(false) }
    override fun seekToPreviousMediaItem() = whenSeen { onSkip(false) }

    private inline fun whenSeen(action: () -> Unit) {
        if (inSight()) action()
    }
}

/**
 * The default renderers, with the text renderer decoding subtitle files itself (Media3's established path, which
 * asks the decoded file for the lines at any position, so a seek into a line shows it at once). Cues Reflux's own
 * PGS extractor hands over ready-made are taken as they are in this mode too.
 *
 * Sound the device's own decoders refuse (AC-3, E-AC-3, DTS, TrueHD on most phones and tablets) is decoded by FFmpeg
 * in software where the build has it (B-230, [SoftwareAudio]). Its renderer comes after the platform's, so a hardware decoder, or passthrough to a receiver,
 * is still chosen whenever there is one; and a platform decoder that fails to start gives way to the next.
 */
private class SubtitleRenderers(context: Context, refused: Set<String>, private val soundLost: (WaitingOutput) -> Unit) : androidx.media3.exoplayer.DefaultRenderersFactory(context) {
    init {
        setMediaCodecSelector { mimeType, secure, tunneling ->
            androidx.media3.exoplayer.mediacodec.MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, secure, tunneling).filter { it.name !in refused }
        }
        setExtensionRendererMode(EXTENSION_RENDERER_MODE_ON)
        setEnableDecoderFallback(true)
        // The device's own output changes the speed, and so of what is already waiting in it. Changed by the engine before it gets there, half a
        // second of the old speed was heard, and seen, after a hold began and after it ended (B-365: 800 ms and 650 ms on a tablet).
        setEnableAudioOutputPlaybackParameters(true)
    }

    override fun buildAudioSink(context: Context, enableFloatOutput: Boolean, enableAudioTrackPlaybackParams: Boolean): androidx.media3.exoplayer.audio.AudioSink =
        androidx.media3.exoplayer.audio.DefaultAudioSink.Builder(context).setEnableFloatOutput(enableFloatOutput)
            .setEnableAudioOutputPlaybackParameters(enableAudioTrackPlaybackParams)
            .setAudioOutputProvider(PausedOutputs(androidx.media3.exoplayer.audio.audioTrackOutputs(context, SteadyTracks, dev.reflux.core.playback.PlaybackController.SPEEDS.max().toFloat()), soundLost)).build()

    override fun buildAudioRenderers(
        context: Context,
        extensionRendererMode: Int,
        mediaCodecSelector: androidx.media3.exoplayer.mediacodec.MediaCodecSelector,
        enableDecoderFallback: Boolean,
        audioSink: androidx.media3.exoplayer.audio.AudioSink,
        eventHandler: android.os.Handler,
        eventListener: androidx.media3.exoplayer.audio.AudioRendererEventListener,
        out: ArrayList<androidx.media3.exoplayer.Renderer>,
    ) {
        super.buildAudioRenderers(context, extensionRendererMode, mediaCodecSelector, enableDecoderFallback, audioSink, eventHandler, eventListener, out)
        out.replaceAll(SoftwareAudio::prepared)
    }

    override fun buildTextRenderers(
        context: Context,
        output: androidx.media3.exoplayer.text.TextOutput,
        outputLooper: android.os.Looper,
        extensionRendererMode: Int,
        out: ArrayList<androidx.media3.exoplayer.Renderer>,
    ) {
        out += DrawsWhilePaused(androidx.media3.exoplayer.text.TextRenderer(output, outputLooper).apply { experimentalSetLegacyDecodingEnabled(true) })
    }
}

/**
 * Decoding a subtitle file itself, Media3's text renderer changes no line unless it is started, and paused it is not: the line the
 * viewer jumped to waited for Play (B-284). It has no clock that starting would set going, so it is started for the length of each
 * pass and is, to the engine, as paused as before.
 */
private class DrawsWhilePaused(private val text: androidx.media3.exoplayer.Renderer) : androidx.media3.exoplayer.ForwardingRenderer(text) {
    override fun render(positionUs: Long, elapsedRealtimeUs: Long) {
        val lent = text.state == androidx.media3.exoplayer.Renderer.STATE_ENABLED
        if (lent) text.start()
        try {
            super.render(positionUs, elapsedRealtimeUs)
        } finally {
            if (lent) text.stop()
        }
    }
}
