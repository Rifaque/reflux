package dev.reflux.playback.mpv

import com.sun.jna.Pointer
import dev.reflux.core.net.Redaction
import dev.reflux.core.playback.DecoderInUse
import dev.reflux.core.playback.DeviceCapabilities
import dev.reflux.core.playback.PlaybackFailure
import dev.reflux.core.playback.PlaybackRequest
import dev.reflux.core.playback.Player
import dev.reflux.core.playback.AudioCodec
import dev.reflux.core.playback.HdrOutputMode
import dev.reflux.core.playback.OutputInUse
import dev.reflux.core.playback.PictureAbilities
import dev.reflux.core.playback.PictureAdjust
import dev.reflux.core.playback.PlayerState
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.TrackType
import dev.reflux.core.playback.SubtitleAttachment
import dev.reflux.core.playback.SubtitleColor
import dev.reflux.core.playback.SubtitleStyle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.net.URI
import java.nio.file.Path
import kotlin.math.roundToInt
import kotlin.math.roundToLong

/**
 * Desktop playback engine backed by libmpv.
 *
 * mpv supplies hardware decoding, libplacebo tone mapping, broad format support, and libass subtitles.
 * Reflux drives it purely through the [Player] contract; user mpv configuration is deliberately not loaded so
 * the default experience is the same on every machine.
 *
 * @param options extra mpv options, e.g. `wid` for embedding into a native window.
 */
class MpvPlayer private constructor(
    private val mpv: LibMpv,
    private val handle: Pointer,
    override val capabilities: DeviceCapabilities,
    private val log: ((String) -> Unit)?,
    private val onDecode: ((DecodeObservation) -> Unit)?,
    private val onAudioOutput: ((source: Int, output: Int) -> Unit)?,
    private val onOutput: ((OutputInUse) -> Unit)? = null,
) : Player {
    private val mutableState = MutableStateFlow(PlayerState())
    override val state: StateFlow<PlayerState> = mutableState.asStateFlow()

    @Volatile private var closed = false

    /** Whether the current file's decoding has been reported (once per file, at its first frame). */
    private var decodeReported = false

    /** What to attach once the current file is open. */
    @Volatile private var lateSubtitles: List<SubtitleAttachment> = emptyList()

    /** Which load a late subtitle's answer belongs to: one can outlive the file it was asked for. */
    @Volatile private var loads = 0L

    /** Whether the current file's audio output has been reported (once per file, once it is known). */
    private var outputReported = false
    private var pictureChecked = false

    /** Whether the current file was opened and its tracks chosen, whatever became of them. */
    private var opened = false
    private val eventThread = Thread(::eventLoop, "mpv-events").apply { isDaemon = true }

    /** Read once, here: [setPicture] is called where nothing may wait for the engine. */
    private val ownAspect = mpv.getString(handle, MpvPicture.OWN_ASPECT_PROPERTY) ?: MpvPicture.OWN_ASPECT

    /** What the engine is asked for with [adjust]. */
    internal fun pictureProperties(adjust: PictureAdjust): List<Pair<String, String>> = MpvPicture.properties(adjust, ownAspect)

    init {
        Property.entries.forEach { mpv.mpv_observe_property(handle, it.ordinal.toLong(), it.mpvName, it.format) }
        eventThread.start()
    }

    /** What was last asked for, to tell a file that was cut short from a source that stopped. */
    @Volatile
    private var loaded: String? = null

    override fun load(request: PlaybackRequest) {
        loads++
        loaded = request.target.uri
        mutableState.value = PlayerState(status = PlayerStatus.LOADING, volume = state.value.volume, muted = state.value.muted)
        // `start` and `sub-files` are per-load options; reset them on every load.
        setProperty("start", request.startPositionMs?.let { "+" + (it / 1000.0) } ?: "none")
        // Each file starts with the subtitles on time; the viewer's delay was for the last title (SUB-03).
        setProperty("sub-delay", "0.0")
        command("change-list", "sub-files", "clr", "")
        val (late, atOnce) = request.subtitles.partition { it.arrivesLate }
        atOnce.forEach { command("change-list", "sub-files", "append", mpvPath(it.target.uri)) }
        lateSubtitles = late
        setProperty("http-header-fields", headerFields(request.target.headers))
        setProperty("force-media-title", request.title)
        setProperty("pause", "no")
        command("loadfile", mpvPath(request.target.uri), "replace")
    }

    override fun play() = setProperty("pause", "no")
    override fun pause() = setProperty("pause", "yes")
    override fun seekTo(positionMs: Long) = command("seek", (positionMs / 1000.0).toString(), "absolute+exact")
    override fun setSpeed(speed: Double) = setProperty("speed", speed.toString())
    override fun setVolume(volume: Int) = setProperty("volume", volume.coerceIn(0, 100).toString())
    override fun setMuted(muted: Boolean) = setProperty("mute", if (muted) "yes" else "no")
    override fun selectAudio(trackId: String) = setProperty("aid", trackId)
    override fun selectNoAudio() = setProperty("aid", "no")
    override fun selectSubtitle(trackId: String?) = setProperty("sid", trackId ?: "no")

    private var subtitleStyle = SubtitleStyle.DEFAULT
    private var subtitleClearance = 0f

    // sub-pos is where the bottom of a subtitle sits, in percent of the window's height from the top.
    override fun setSubtitleClearance(fraction: Float) {
        subtitleClearance = fraction
        setProperty("sub-pos", subtitlePosition(SubtitleStyle.lift(subtitleStyle, fraction)).toString())
    }

    override fun setSubtitleStyle(style: SubtitleStyle) {
        subtitleStyle = style.normalized()
        subtitleProperties(subtitleStyle).forEach { (name, value) -> setProperty(name, value) }
        setProperty("sub-pos", subtitlePosition(SubtitleStyle.lift(subtitleStyle, subtitleClearance)).toString())
    }

    override fun stop() {
        command("stop")
    }

    /**
     * Selects video track [trackId] again. libmpv turns video off when a render context is freed during playback; the Linux
     * integrated picture asks for it back after making the render context again in a new OpenGL context (LinuxGlVideo).
     */
    override fun selectVideo(trackId: String) = setProperty("vid", trackId)

    override val pictureAbilities: PictureAbilities = PictureAbilities(aspectAndZoom = true, deinterlace = true, colour = true)

    override fun setPicture(adjust: PictureAdjust) = pictureProperties(adjust).forEach { (name, value) -> setProperty(name, value) }

    override val supportsSubtitleDelay: Boolean get() = true

    override fun setSubtitleDelay(seconds: Double) = setProperty("sub-delay", seconds.toString())

    override fun setAudioPassthrough(formats: Set<AudioCodec>) = setProperty("audio-spdif", MpvPicture.spdif(formats))

    override fun setHdrOutput(mode: HdrOutputMode) = setProperty("target-colorspace-hint", MpvPicture.colourspaceHint(mode))

    /** One of the engine's properties as text (`hwdec-current`, `current-vo`, `frame-drop-count`...), for diagnostics; read only. */
    fun property(name: String): String? = if (closed) null else mpv.getString(handle, name)

    /** One picture of the film in its own size: rows of [stride] bytes, four to a pixel (blue, green, red, unused). */
    class Still(val width: Int, val height: Int, val stride: Int, val pixels: ByteArray)

    @Volatile private var wanted: ((Still?) -> Unit)? = null

    /**
     * Asks for the picture being shown, without subtitles or anything over it. [onStill] is called on the engine's own thread, with null
     * where there is none; an earlier request that was not answered yet is answered with null.
     */
    fun still(onStill: (Still?) -> Unit) {
        wanted?.invoke(null)
        wanted = onStill
        if (closed || mpv.mpv_command_async(handle, STILL, arrayOf("screenshot-raw", "video", null)) < 0) answer(null)
    }

    private fun answer(still: Still?) {
        val asked = wanted
        wanted = null
        asked?.invoke(still)
    }

    private fun stillOf(event: MpvEvent): Still? {
        // `mpv_event_command` is one node.
        val node = event.data?.takeIf { event.error >= 0 }?.let(::MpvNode) ?: return null
        val width = node["w"]?.number?.toInt() ?: return null
        val height = node["h"]?.number?.toInt() ?: return null
        val stride = node["stride"]?.number?.toInt() ?: return null
        if (width <= 0 || height <= 0 || node["format"]?.text != "bgr0") return null
        return node["data"]?.bytes?.takeIf { it.size >= stride.toLong() * height }?.let { Still(width, height, stride, it) }
    }

    /** The engine's handle, for its render context (MpvGlRender). */
    internal val handlePointer: Pointer get() = handle

    /** The name its library was loaded by. */
    internal val libraryName: String get() = LibMpv.loadedName

    override fun close() {
        if (closed) return
        closed = true
        mpv.mpv_wakeup(handle)
        eventThread.join(2_000)
        mpv.mpv_terminate_destroy(handle)
    }

    private fun setProperty(name: String, value: String) = command("set", name, value)

    /**
     * Queues a command for the engine and returns at once; the engine runs them in order and their effect
     * shows in [state]. Nothing here waits for the engine: callers are usually the UI thread, and an engine
     * that is busy or stuck (opening a network file, starting its video output) must not take the
     * interface with it.
     */
    private fun command(vararg args: String) {
        if (!closed) mpv.mpv_command_async(handle, 0, arrayOf(*args, null))
    }

    private fun addLate(subtitle: SubtitleAttachment) {
        if (!closed) mpv.mpv_command_async(handle, loads, arrayOf("sub-add", mpvPath(subtitle.target.uri), "auto", "", subtitle.language.orEmpty(), null))
    }

    private fun eventLoop() {
        while (!closed) {
            val event = MpvEvent(mpv.mpv_wait_event(handle, -1.0))
            when (event.eventId) {
                LibMpv.EVENT_SHUTDOWN -> {
                    // The user closed mpv's own window (standalone use) or the player is being destroyed.
                    mutableState.update { if (it.status == PlayerStatus.ENDED) it else it.copy(status = PlayerStatus.IDLE) }
                    return
                }
                LibMpv.EVENT_START_FILE -> {
                    decodeReported = false
                    outputReported = false
                    pictureChecked = false
                    opened = false
                    mutableState.update { it.copy(status = PlayerStatus.LOADING, failure = null, error = null, unsupportedVideoCodecs = emptyList()) }
                }
                // Read tracks synchronously so external subtitles and status become visible together, and with
                // them the tracks mpv chose on opening the file (its default subtitle, say): a selection
                // published later would let a decision made from the tracks be taken against no selection.
                LibMpv.EVENT_FILE_LOADED -> {
                    opened = true
                    val tracks = MpvTracks.playerTracks(mpv.getString(handle, "track-list"))
                    val audio = trackId(mpv.getString(handle, "aid"))
                    val subtitle = trackId(mpv.getString(handle, "sid"))
                    mutableState.update {
                        it.copy(status = runningStatus(), tracks = tracks, selectedAudioId = audio, selectedSubtitleId = subtitle)
                    }
                    // Asynchronous, unlike `sub-files`: the picture does not wait for a file a server is still making.
                    lateSubtitles.forEach { addLate(it) }
                    lateSubtitles = emptyList()
                }
                // The only word of a late subtitle that failed: unlike `sub-files`, nothing else stops or logs it.
                LibMpv.EVENT_COMMAND_REPLY -> if (event.replyUserdata == STILL) {
                    answer(runCatching { stillOf(event) }.getOrNull())
                } else if (event.error < 0 && event.replyUserdata == loads) {
                    mutableState.update { it.copy(subtitlesNotLoaded = it.subtitlesNotLoaded + 1) }
                }
                LibMpv.EVENT_PLAYBACK_RESTART -> if (!pictureChecked && pictureUndecodable()) {
                    // libmpv would play the sound on over nothing. Said first, so that the stop is not taken for a viewer's.
                    mutableState.update {
                        it.copy(
                            status = PlayerStatus.ERROR, failure = PlaybackFailure.UNSUPPORTED, error = "no decoder for the video",
                            unsupportedVideoCodecs = codecsOf(it),
                        )
                    }
                    command("stop")
                } else {
                    pictureChecked = true
                    mutableState.update { it.copy(status = runningStatus()) }
                    noteDecoder()
                    noteOutput()
                    if (!decodeReported && onDecode != null) reportDecode(onDecode)
                    if (!outputReported && onAudioOutput != null) reportAudioOutput(onAudioOutput)
                }
                LibMpv.EVENT_END_FILE -> event.data?.let { onEndFile(MpvEventEndFile(it)) }
                LibMpv.EVENT_PROPERTY_CHANGE -> event.data?.let { onProperty(event.replyUserdata.toInt(), MpvEventProperty(it)) }
                LibMpv.EVENT_LOG_MESSAGE -> event.data?.let { data ->
                    val message = MpvEventLogMessage(data)
                    log?.invoke(Redaction.redact("[${message.level}][${message.prefix}] ${message.text.orEmpty().trimEnd()}"))
                }
            }
        }
    }

    /** What decoded this file's first frame, for what is known about this machine ([DecodeEvidence.with]). */
    private fun reportDecode(onDecode: (DecodeObservation) -> Unit) {
        val observation = DecodeEvidence.observation(
            hwdecCurrent = mpv.getString(handle, "hwdec-current"),
            codec = mpv.getString(handle, "video-format"),
            width = mpv.getString(handle, "video-dec-params/w")?.toIntOrNull(),
            height = mpv.getString(handle, "video-dec-params/h")?.toIntOrNull(),
            hwPixelFormat = mpv.getString(handle, "video-dec-params/hw-pixelformat"),
            pixelFormat = mpv.getString(handle, "video-dec-params/pixelformat"),
        ) ?: return
        decodeReported = true
        runCatching { onDecode(observation) }
    }

    /** What is really decoding, for comparing with the plan. */
    private fun noteDecoder() {
        val current = mpv.getString(handle, "hwdec-current") ?: return
        val decoder = DecoderInUse(current.takeIf { MpvDecodeProbe.hardwareInUse(it) } ?: mpv.getString(handle, "video-codec"), MpvDecodeProbe.hardwareInUse(current))
        mutableState.update { it.copy(videoDecoder = decoder) }
    }

    /** What the outputs are, as the engine names them, once playback has started (PLAY-14). */
    private fun noteOutput() {
        val output = MpvOutput.read { mpv.getString(handle, it) } ?: return
        mutableState.update { it.copy(output = output) }
        onOutput?.let { runCatching { it(output) } }
    }

    /** How many channels the output took, against how many there were, for what is known about this machine. */
    private fun reportAudioOutput(onAudioOutput: (Int, Int) -> Unit) {
        val source = mpv.getString(handle, "audio-params/channel-count")?.toIntOrNull()?.takeIf { it > 0 } ?: return
        val output = mpv.getString(handle, "audio-out-params/channel-count")?.toIntOrNull()?.takeIf { it > 0 } ?: return
        outputReported = true
        runCatching { onAudioOutput(source, output) }
    }

    private fun onEndFile(end: MpvEventEndFile) {
        mutableState.update {
            when (end.reason) {
                // mpv reports a stream that stops arriving (its server gone mid-playback, a cut-off file) as the end
                // of the file. Only an end at the file's running time is one; an earlier end is the media becoming
                // unreachable, and the position reached stays rather than becoming "watched to the end".
                LibMpv.END_FILE_REASON_EOF -> if (endedEarly(it)) {
                    // A file that is still there was cut short; anything else stopped being sent.
                    val failure = if (cutShort(loaded)) PlaybackFailure.INCOMPLETE else PlaybackFailure.UNREACHABLE
                    it.copy(status = PlayerStatus.ERROR, failure = failure, error = "the stream ended before the end of the media")
                } else {
                    it.copy(status = PlayerStatus.ENDED, positionMs = it.durationMs ?: it.positionMs)
                }
                LibMpv.END_FILE_REASON_ERROR ->
                    failureOf(end.error, opened).let { failure ->
                        val codecs = if (failure == PlaybackFailure.UNSUPPORTED) codecsOf(it) else emptyList()
                        it.copy(status = PlayerStatus.ERROR, failure = failure, error = mpv.mpv_error_string(end.error), unsupportedVideoCodecs = codecs)
                    }
                // A stop caused by loading the next file is followed by START_FILE; plain stops go idle.
                // One caused by a picture nothing decodes has already been said to be that.
                else -> if (it.status == PlayerStatus.ERROR) it else it.copy(status = PlayerStatus.IDLE)
            }
        }
    }

    /**
     * Whether the file has a picture and this libmpv's FFmpeg has no decoder for any of it, as a distribution that leaves
     * patented decoders out has none for HEVC. A picture that is off for another reason (the Linux render context being made
     * again) has a decoder, and is not this.
     */
    private fun pictureUndecodable(): Boolean {
        if (trackId(mpv.getString(handle, "vid")) != null) return false
        val codecs = MpvTracks.playerTracks(mpv.getString(handle, "track-list")).filter { it.type == TrackType.VIDEO }.map { it.codec }
        if (codecs.isEmpty()) return false
        val decoded = MpvTracks.decodedCodecs(mpv.getString(handle, "decoder-list"))
        return decoded.isNotEmpty() && codecs.none { it in decoded }
    }

    private fun codecsOf(state: PlayerState): List<String> = state.videoTracks.map { it.codec ?: "unknown" }.distinct()

    private fun onProperty(index: Int, event: MpvEventProperty) {
        val property = Property.entries.getOrNull(index) ?: return
        val data = event.data
        // A property without a value is the engine letting go of a file. What was known about that file
        // stays: the duration in particular is what makes its ending count as watched, and the engine
        // withdraws it at the same moment it reports the ending. The next load starts from a clean state.
        if (event.format == LibMpv.FORMAT_NONE || data == null) return
        mutableState.update { state ->
            // Once a file has ended, its final position and duration are the record of that ending.
            if (state.status == PlayerStatus.ENDED && (property == Property.TIME_POS || property == Property.DURATION)) return@update state
            when (property) {
                Property.TIME_POS -> state.copy(positionMs = (data.getDouble(0) * 1000).roundToLong().coerceAtLeast(0))
                Property.DURATION -> state.copy(durationMs = (data.getDouble(0) * 1000).roundToLong())
                Property.SPEED -> state.copy(speed = data.getDouble(0))
                Property.VOLUME -> state.copy(volume = data.getDouble(0).roundToLong().toInt())
                Property.MUTE -> state.copy(muted = data.getInt(0) != 0)
                Property.TRACK_LIST -> state.copy(tracks = MpvTracks.playerTracks(data.getPointer(0)?.getString(0, "UTF-8")))
                Property.CHAPTERS -> state.copy(chapters = MpvTracks.chapters(data.getPointer(0)?.getString(0, "UTF-8")))
                Property.AID -> state.copy(selectedAudioId = trackId(data.getPointer(0)?.getString(0, "UTF-8")))
                Property.SID -> state.copy(selectedSubtitleId = trackId(data.getPointer(0)?.getString(0, "UTF-8")))
                Property.VID -> state.copy(selectedVideoId = trackId(data.getPointer(0)?.getString(0, "UTF-8")))
                Property.PAUSE, Property.PAUSED_FOR_CACHE, Property.SEEKING ->
                    if (state.status in RUNNING_STATES) state.copy(status = runningStatus()) else state
            }
        }
    }

    private fun trackId(value: String?): String? = value?.takeIf { it != "no" && it != "auto" }

    /** Playing, paused, or buffering, from mpv's current flags. */
    private fun runningStatus(): PlayerStatus = when {
        flag("pause") -> PlayerStatus.PAUSED
        flag("paused-for-cache") || flag("seeking") -> PlayerStatus.BUFFERING
        else -> PlayerStatus.PLAYING
    }

    private fun flag(name: String): Boolean = mpv.getString(handle, name) == "yes"

    private enum class Property(val mpvName: String, val format: Int) {
        TIME_POS("time-pos", LibMpv.FORMAT_DOUBLE),
        DURATION("duration", LibMpv.FORMAT_DOUBLE),
        SPEED("speed", LibMpv.FORMAT_DOUBLE),
        VOLUME("volume", LibMpv.FORMAT_DOUBLE),
        MUTE("mute", LibMpv.FORMAT_FLAG),
        PAUSE("pause", LibMpv.FORMAT_FLAG),
        PAUSED_FOR_CACHE("paused-for-cache", LibMpv.FORMAT_FLAG),
        SEEKING("seeking", LibMpv.FORMAT_FLAG),
        TRACK_LIST("track-list", LibMpv.FORMAT_STRING),
        CHAPTERS("chapter-list", LibMpv.FORMAT_STRING),
        AID("aid", LibMpv.FORMAT_STRING),
        VID("vid", LibMpv.FORMAT_STRING),
        SID("sid", LibMpv.FORMAT_STRING),
    }

    companion object {
        /** The answer to [still], told from those to subtitles that arrive late ([loads], which only counts up). */
        private const val STILL = -1L

        private val RUNNING_STATES = setOf(PlayerStatus.PLAYING, PlayerStatus.PAUSED, PlayerStatus.BUFFERING)

        /** Options that make libmpv behave as an embedded engine with Reflux's defaults. */
        val defaultOptions: Map<String, String> = defaultOptions(System.getProperty("os.name"))

        /** The options every engine starts with on [os] (an `os.name`). */
        internal fun defaultOptions(os: String): Map<String, String> = linkedMapOf(
            "config" to "no",
            "terminal" to "no",
            "idle" to "yes",
            "keep-open" to "no",
            "input-default-bindings" to "no",
            "input-vo-keyboard" to "no",
            "osc" to "no",
            "ytdl" to "no",
            "sub-auto" to "no",
            "audio-file-auto" to "no",
            "hwdec" to "auto-safe",
            // gpu-next first; plain outputs keep playback working without usable GPU drivers (VMs, remote desktops).
            "vo" to if (os.startsWith("Windows")) "gpu-next,gpu" else "gpu-next,gpu,xv,x11",
            // Where decoding is slower than the film, frames that are already late are skipped before they are decoded too. With
            // libmpv's own choice they are only dropped afterwards, which saves no time: the picture falls ever further behind
            // the sound (B-139). A film that is decoded in time is played as before.
            "framedrop" to "decoder+vo",
            // A missing or disconnected audio device must not stop video playback.
            "audio-fallback-to-null" to "yes",
        ).apply {
            // B-108, B-131: on Linux, the sound server's outputs and ALSA only. Left to every output it was built with, libmpv
            // took the sound card through sndio while the sound server was away, and could wait there without ever starting
            // (measured in the QA VM, 2026-12-04); with these it falls back to no sound and the picture plays.
            if (os.startsWith("Linux")) put("ao", LINUX_AUDIO_OUTPUTS)
        }

        /** The audio outputs libmpv may use on Linux, in order (B-108). */
        internal const val LINUX_AUDIO_OUTPUTS = "pipewire,pulse,alsa"

        /**
         * Why the last engine or probe could not be made, in words for the diagnostics log (never shown as it is, and
         * with no address or credential in it); null once one was made.
         */
        @Volatile
        var lastFailure: String? = null
            internal set

        /** Whether libmpv can be loaded on this machine. */
        val isAvailable: Boolean by lazy { LibMpv.loadOrNull() != null }

        /**
         * Creates a player, or returns null if libmpv is missing or fails to initialize.
         *
         * @param options merged over [defaultOptions]; use `vo=null`/`ao=null` for headless use.
         * @param log receives the engine's own verbose log, line by line, with credentials removed. The engine's
         *   `log-file` is not used for it: what it writes cannot be redacted, and it records every option it is
         *   given, the HTTP headers of a server's stream with its access token among them.
         * @param onDecode told, once per file, how its video was decoded (from the engine's event thread).
         * @param onAudioOutput told, once per file, how many channels went in and came out (likewise).
         * @param onOutput told, once per file, which outputs the engine used and the picture's signal (likewise; PLAY-14).
         */
        fun create(
            capabilities: DeviceCapabilities,
            options: Map<String, String> = emptyMap(),
            log: ((String) -> Unit)? = null,
            onDecode: ((DecodeObservation) -> Unit)? = null,
            onAudioOutput: ((source: Int, output: Int) -> Unit)? = null,
            onOutput: ((OutputInUse) -> Unit)? = null,
        ): MpvPlayer? {
            val mpv = LibMpv.loadOrNull() ?: return null
            val handle = mpv.createHandle() ?: return null
            (defaultOptions + options - "log-file").forEach { (name, value) ->
                if (mpv.mpv_set_option_string(handle, name, value) < 0 && name in LIST_OPTIONS) {
                    // One name this build of libmpv lacks rejects the whole list (Ubuntu's has no "x11" GPU context): keep the
                    // ones it knows, in order (B-058).
                    knownEntries(value) { entry -> mpv.mpv_set_option_string(handle, name, entry) >= 0 }
                        ?.let { mpv.mpv_set_option_string(handle, name, it) }
                }
            }
            val initialized = mpv.mpv_initialize(handle)
            if (initialized < 0) {
                lastFailure = "libmpv could not initialize: " + runCatching { mpv.mpv_error_string(initialized) }.getOrDefault("error $initialized")
                mpv.mpv_terminate_destroy(handle)
                return null
            }
            lastFailure = null
            if (log != null) mpv.mpv_request_log_messages(handle, "debug")
            return MpvPlayer(mpv, handle, capabilities, log, onDecode, onAudioOutput, onOutput)
        }

        /** Options whose value is a list of names in order of preference, any of which a build may not have. */
        internal val LIST_OPTIONS = setOf("gpu-context", "gpu-api", "vo", "ao")

        /**
         * The entries of the list [value] that [accepts] takes one at a time, in their order, joined again; null when it
         * takes none of them.
         */
        internal fun knownEntries(value: String, accepts: (String) -> Boolean): String? =
            value.split(',').map { it.trim() }.filter { it.isNotEmpty() && accepts(it) }.takeIf { it.isNotEmpty() }?.joinToString(",")

        /** How far short of its running time a file may end and still have played to its end. */
        internal const val END_TOLERANCE_MS: Long = 15_000

        /** Whether [uri] is a file on this computer that is still there to be read. */
        internal fun cutShort(uri: String?): Boolean =
            uri != null && uri.startsWith("file:") && runCatching { java.nio.file.Files.isReadable(java.nio.file.Path.of(java.net.URI(uri))) }.getOrDefault(false)

        internal fun endedEarly(state: PlayerState): Boolean =
            state.durationMs.let { it != null && state.positionMs < it - END_TOLERANCE_MS }

        internal fun failureOf(error: Int, opened: Boolean = false): PlaybackFailure = when {
            // mpv 0.37 ends a file whose picture it cannot decode at once, its sound too, and gives no reason: opened, and nothing of it played.
            error == LibMpv.ERROR_GENERIC && opened -> PlaybackFailure.UNSUPPORTED
            else -> failureOf(error)
        }

        private fun failureOf(error: Int): PlaybackFailure = when (error) {
            LibMpv.ERROR_LOADING_FAILED -> PlaybackFailure.UNREACHABLE
            LibMpv.ERROR_UNKNOWN_FORMAT, LibMpv.ERROR_NOTHING_TO_PLAY, LibMpv.ERROR_UNSUPPORTED -> PlaybackFailure.UNSUPPORTED
            LibMpv.ERROR_AO_INIT_FAILED, LibMpv.ERROR_VO_INIT_FAILED -> PlaybackFailure.OUTPUT
            else -> PlaybackFailure.UNKNOWN
        }

        /**
         * [headers] as the value of mpv's `http-header-fields`, a comma-separated list: commas within a value
         * are escaped, or the value is cut there and sent in pieces (a Jellyfin token never left the engine).
         */
        internal fun headerFields(headers: Map<String, String>): String =
            headers.entries.joinToString(",") { "${it.key}: ${it.value}".replace("\\", "\\\\").replace(",", "\\,") }

        /** mpv takes plain paths for local files and URLs for everything else. */
        internal fun mpvPath(uri: String): String =
            if (uri.startsWith("file:")) Path.of(URI(uri)).toString() else uri

        /** The `sub-pos` that puts the bottom line [lift] (0–1) of the window above its usual place (100 is mpv's own place). */
        internal fun subtitlePosition(lift: Float): Int = 100 - (lift.coerceIn(0f, SubtitleStyle.MAX_CLEARANCE) * 100).roundToInt()

        /**
         * The engine's properties for [style] (RC 1 Part 2, J), by mpv 0.38 and later's names and, after them, 0.37's (Ubuntu 24.04),
         * which a newer engine keeps as aliases or refuses without effect. Text subtitles take all of it. A styled (ASS/SSA) track
         * keeps its author's look: `sub-ass-override` stays `scale` (its size follows `sub-scale`, nothing else changes) unless
         * the viewer asked to restyle it, which is `force`. Picture subtitles take only the scale and the place.
         */
        internal fun subtitleProperties(style: SubtitleStyle): List<Pair<String, String>> {
            val outline = style.outline.sizePx
            val box = style.background
            return listOf(
                "sub-scale" to (style.size / 100.0).toString(),
                "sub-ass-override" to if (style.restyleStyled) "force" else "scale",
                "sub-color" to style.text.mpv(),
                "sub-border-style" to if (box != null) "background-box" else "outline-and-shadow",
                "sub-back-color" to (box?.mpv(style.backgroundOpacity) ?: "#00000000"),
                "sub-outline-size" to outline.toString(),
                "sub-outline-color" to SubtitleColor.BLACK.mpv(),
                "sub-shadow-offset" to if (style.shadow) "1.5" else "0",
                "sub-shadow-color" to SubtitleColor.BLACK.mpv(if (style.shadow) 70 else 0),
                // mpv 0.37's names for the outline.
                "sub-border-size" to outline.toString(),
                "sub-border-color" to SubtitleColor.BLACK.mpv(),
            )
        }
    }
}
