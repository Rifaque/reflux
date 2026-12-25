package dev.reflux.core.playback

import dev.reflux.core.source.PlaybackTarget
import kotlinx.coroutines.flow.StateFlow

/**
 * What a player is doing. [BUFFERING] is playback that wants to run and is waiting for data or for a seek to
 * land; a paused player is [PAUSED] even while it seeks, so the status always says what Play/Pause would do.
 */
enum class PlayerStatus { IDLE, LOADING, BUFFERING, PLAYING, PAUSED, ENDED, ERROR }

enum class TrackType { VIDEO, AUDIO, SUBTITLE }

/** What the engine does with an HDR picture (PLAY-03). */
enum class HdrOutputMode { AUTOMATIC, SDR }

/** A track as reported by a playback engine. [id] is engine-specific and opaque to product logic. */
data class PlayerTrack(
    val id: String,
    val type: TrackType,
    val language: String? = null,
    val title: String? = null,
    val codec: String? = null,
    val channels: Int? = null,
    val default: Boolean = false,
    val forced: Boolean = false,
    val hearingImpaired: Boolean = false,
    val external: Boolean = false,
    /**
     * Its place among the media's tracks of this type: in the file, or for an external track among the request's
     * attachments. This is how a plan's track is found, whichever engine has it. Null when the engine cannot say.
     */
    val position: Int? = null,
)

/** The video decoder an engine is really using. [hardware] is null when it cannot be told. */
data class DecoderInUse(val name: String?, val hardware: Boolean?)

/** Why playback failed, in terms the player UI can explain. The engine's own wording goes in [PlayerState.error]. */
enum class PlaybackFailure {
    /** The media could not be opened: it is missing, was moved, cannot be read, or its source went away. */
    UNREACHABLE,

    /** The media is there and stops before its own end: a copy still being made, or one that was cut short (B-285). */
    INCOMPLETE,

    /** The media was opened but is not something this engine can play. */
    UNSUPPORTED,

    /** The engine could not start video or audio output on this device. */
    OUTPUT,

    UNKNOWN,
}

data class PlayerState(
    val status: PlayerStatus = PlayerStatus.IDLE,
    val positionMs: Long = 0,
    val durationMs: Long? = null,
    val speed: Double = 1.0,
    /** 0..100. */
    val volume: Int = 100,
    val muted: Boolean = false,
    val tracks: List<PlayerTrack> = emptyList(),
    val selectedAudioId: String? = null,
    val selectedSubtitleId: String? = null,
    /** The picture track in use: only a file with more than one has anything to choose (PLAY-12). */
    val selectedVideoId: String? = null,
    val chapters: List<Chapter> = emptyList(),
    /** The codecs of audio tracks the engine found and cannot decode here. They are not in [tracks]. */
    val unsupportedAudioCodecs: List<String> = emptyList(),
    /** Set with [PlaybackFailure.UNSUPPORTED] where it is the picture nothing here decodes: its codecs, as the engine names them. */
    val unsupportedVideoCodecs: List<String> = emptyList(),
    val videoDecoder: DecoderInUse? = null,
    /** What decodes the sound: the device's own decoder, or software where it has none (B-230). Null with passthrough or no sound. */
    val audioDecoder: DecoderInUse? = null,
    /** Set with [PlayerStatus.ERROR]. */
    val failure: PlaybackFailure? = null,
    /** The engine's description of [failure], for diagnostics rather than for display. */
    val error: String? = null,
    /** How many [SubtitleAttachment.arrivesLate] files never arrived. The media plays on without them. */
    val subtitlesNotLoaded: Int = 0,
    /**
     * Whether the engine can move within this media: false when it has said it cannot, null when it has not said.
     * Only the engine knows: Media3 can find no index in a file that FFmpeg seeks through, and no source reports that.
     */
    val seekable: Boolean? = null,
    /** What the engine really used for this playback, read once it had started (PLAY-14); null before that. */
    val output: OutputInUse? = null,
) {
    val audioTracks: List<PlayerTrack> get() = tracks.filter { it.type == TrackType.AUDIO }
    val subtitleTracks: List<PlayerTrack> get() = tracks.filter { it.type == TrackType.SUBTITLE }

    /** The picture tracks the engine offers; cover art is not one. */
    val videoTracks: List<PlayerTrack> get() = tracks.filter { it.type == TrackType.VIDEO }

    /**
     * The media has sound and none of it is playing: picture without audio, which no engine counts as a failure.
     * Reflux has no way to turn audio off, so no track in use means none could be used.
     */
    val audioUnavailable: Boolean
        get() = (status == PlayerStatus.PLAYING || status == PlayerStatus.PAUSED) && selectedAudioId == null &&
            (audioTracks.isNotEmpty() || unsupportedAudioCodecs.isNotEmpty())
}

/** An external subtitle file to attach when a version is loaded. */
data class SubtitleAttachment(
    val target: PlaybackTarget,
    val language: String?,
    val forced: Boolean = false,
    val hearingImpaired: Boolean = false,
    /**
     * A server makes this file when asked, which can take a minute on a large film (49 s seen for PGS in 5.6 GB), so
     * the picture must not wait for it: the engine attaches it after the media has opened, whenever it comes.
     */
    val arrivesLate: Boolean = false,
)

/** Which audio track a plan wants of the engine. */
sealed interface AudioDirective {
    /** Only one is there to take (a converted stream), or nothing is known of them. */
    data object EngineChoice : AudioDirective

    /** The track at this [PlayerTrack.position]. [explicit]: a viewer's, so it is this track or none. */
    data class Track(val position: Int, val explicit: Boolean = false) : AudioDirective

    /** The wanted track cannot play. No other takes its place. */
    data object None : AudioDirective
}

/** Which subtitle a plan wants of the engine. */
sealed interface SubtitleDirective {
    data object EngineChoice : SubtitleDirective
    data object Off : SubtitleDirective
    data class Embedded(val position: Int) : SubtitleDirective

    /** The attachment at this place in [PlaybackRequest.subtitles]. */
    data class Attached(val index: Int) : SubtitleDirective
}

data class TrackDirective(val audio: AudioDirective, val subtitle: SubtitleDirective)

data class PlaybackRequest(
    val target: PlaybackTarget,
    val title: String,
    val startPositionMs: Long? = null,
    val subtitles: List<SubtitleAttachment> = emptyList(),
    /** What the plan chose. Null: nothing was planned, and default track selection decides. */
    val tracks: TrackDirective? = null,
)

/**
 * The contract every playback engine implements (Media3 on Android, libmpv on desktop).
 *
 * Commands are asynchronous: they return immediately and their effect appears in [state].
 */
interface Player : AutoCloseable {
    val state: StateFlow<PlayerState>

    /** What this engine can play on this device. */
    val capabilities: DeviceCapabilities

    fun load(request: PlaybackRequest)
    fun play()
    fun pause()
    fun seekTo(positionMs: Long)
    fun setSpeed(speed: Double)
    fun setVolume(volume: Int)
    fun setMuted(muted: Boolean)
    fun selectAudio(trackId: String)

    /** Plays no audio: a plan's track cannot play and no other language may take its place. */
    fun selectNoAudio() {}

    /** Selects a subtitle track, or turns subtitles off with null. */
    fun selectSubtitle(trackId: String?)

    /**
     * Keeps subtitles above the bottom [fraction] (0–1) of the window, where the player's controls are
     * showing; 0 returns them to their usual place. An engine that cannot move its subtitles ignores it.
     */
    fun setSubtitleClearance(fraction: Float) {}

    /**
     * How subtitles look ([SubtitleStyle]): their size, place, colours and outline, applied to what the engine can change of
     * the track showing (its [SubtitleKind]). Kept by the engine across loads until it is told otherwise. An engine that cannot
     * style its subtitles ignores it.
     */
    fun setSubtitleStyle(style: SubtitleStyle) {}

    /**
     * Whether this engine draws a styled (ASS/SSA) track with its author's own look. mpv does; an engine that draws every
     * track as plain text (Media3's cues, drawn by Reflux on Android) does not, and there a [SubtitleStyle] applies to all of it.
     */
    val keepsStyledSubtitles: Boolean get() = true

    /** Which picture controls this engine can honour (PLAY-09); what is not here is not offered. */
    val pictureAbilities: PictureAbilities get() = PictureAbilities.NONE

    /**
     * Applies [adjust] to the picture (PLAY-09). Every control at its first value leaves the picture as the engine draws it
     * with none of this; one the engine cannot honour ([pictureAbilities]) is ignored.
     */
    fun setPicture(adjust: PictureAdjust) {}

    /** Selects a picture track of a file that has more than one (PLAY-12). */
    fun selectVideo(trackId: String) {}

    /**
     * Shows subtitles [seconds] later (earlier when negative) than the file says, for the media loaded (SUB-03). An engine
     * clears it with each load: the next title starts without one.
     */
    fun setSubtitleDelay(seconds: Double) {}

    /** Whether [setSubtitleDelay] does anything here; where it does not the control is not offered. */
    val supportsSubtitleDelay: Boolean get() = false

    /**
     * The formats to hand to the sound output as they are, for what plays now and next (PLAY-01, PLAY-02); empty decodes
     * everything. An engine that cannot pass sound through ignores it. What really went out is [PlayerState.output], never this.
     */
    fun setAudioPassthrough(formats: Set<AudioCodec>) {}

    /** Whether the picture may leave the engine as HDR to a display that shows it, or is always converted to SDR (PLAY-03). */
    fun setHdrOutput(mode: HdrOutputMode) {}

    /** Stops playback and unloads the current media. The player can be reused. */
    fun stop()
}
