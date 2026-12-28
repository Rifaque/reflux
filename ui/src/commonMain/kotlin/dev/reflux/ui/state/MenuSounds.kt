package dev.reflux.ui.state

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/** What can be heard of the menus (F-007). Five, and no more: a sound for everything says nothing. */
enum class MenuSound {
    /** Focus went somewhere. */
    MOVE,

    /** Further in: a page, a panel, the keyboard, the sidebar widening. */
    OPEN,

    /** Back out. */
    CLOSE,

    /** Something chosen took effect where it is. */
    CONFIRM,

    /** Something was refused. */
    REFUSED,
}

/** A platform's way to play a short sound beside whatever else plays. Never blocks, never throws, never takes audio focus. */
interface SoundOutput {
    /** [pcm] is mono, [MenuSoundDesign.RATE] samples a second; [gain] 0 to 1. One that cannot be played now is not played later. */
    fun play(sound: MenuSound, pcm: ShortArray, gain: Float)
}

/**
 * Reflux's own menu sounds, made here out of a few soft tones rather than kept as files: original, and a few kilobytes when
 * made (docs/product/SOUND.md). One small family: a move is the lightest tick; in is a soft pluck (B-217, the developer's choice of five auditioned on a television, D-73) and out a falling fifth;
 * choosing is a muted tap below them; refusing is a low soft note. All far quieter than anything that plays, and none with an
 * edge at either end.
 */
object MenuSoundDesign {
    const val RATE = 48_000

    private class Tone(val from: Double, val to: Double, val level: Double, val decay: Double)

    private fun design(sound: MenuSound): Triple<Int, Double, List<Tone>> = when (sound) {
        MenuSound.MOVE -> Triple(34, 0.030, listOf(Tone(1_244.5, 1_244.5, 1.0, 9.0), Tone(2_489.0, 2_489.0, 0.12, 16.0)))
        MenuSound.OPEN -> Triple(110, 0.036, listOf(Tone(659.3, 659.3, 1.0, 10.0), Tone(1_318.5, 1_318.5, 0.18, 16.0)))
        MenuSound.CLOSE -> Triple(140, 0.033, listOf(Tone(659.3, 440.0, 1.0, 4.4), Tone(1_318.5, 880.0, 0.12, 8.0)))
        MenuSound.CONFIRM -> Triple(80, 0.044, listOf(Tone(329.6, 311.1, 1.0, 7.0), Tone(659.3, 622.3, 0.22, 12.0)))
        MenuSound.REFUSED -> Triple(150, 0.040, listOf(Tone(196.0, 174.6, 1.0, 4.0), Tone(392.0, 349.2, 0.14, 7.0)))
    }

    private val made: Map<MenuSound, ShortArray> by lazy { MenuSound.entries.associateWith(::synthesize) }

    /** Makes them, before they are needed. */
    fun make() {
        made.size
    }

    fun pcm(sound: MenuSound): ShortArray = made.getValue(sound)

    private fun synthesize(sound: MenuSound): ShortArray {
        val (ms, peak, tones) = design(sound)
        val samples = RATE * ms / 1_000
        val wave = DoubleArray(samples)
        for (tone in tones) {
            var phase = 0.0
            for (i in 0 until samples) {
                val t = i.toDouble() / samples
                // A glide even to the ear, done by the first half.
                phase += 2 * PI * tone.from * (tone.to / tone.from).pow(min(1.0, t * 2)) / RATE
                wave[i] += tone.level * sin(phase) * exp(-tone.decay * t)
            }
        }
        // In over 4 ms and out over the last quarter, so nothing clicks.
        val attack = RATE * 4 / 1_000
        for (i in 0 until samples) {
            val rise = if (i < attack) 0.5 - 0.5 * kotlin.math.cos(PI * i / attack) else 1.0
            val left = (samples - 1 - i).toDouble() / (samples / 4)
            wave[i] *= rise * if (left < 1) 0.5 - 0.5 * kotlin.math.cos(PI * left) else 1.0
        }
        val loudest = wave.maxOf { kotlin.math.abs(it) }
        return ShortArray(samples) { (wave[it] / loudest * peak * Short.MAX_VALUE).toInt().toShort() }
    }
}

/**
 * The one way Reflux's menus are heard (F-007), as [Haptics] is the one way they are felt. Here alone are the viewer's choice
 * and the limits: only for a controller, a remote or a keyboard's arrows; never in the player and never while something plays
 * beside the page; never more often than the ear follows, and softer as it goes on; nothing at all without a way to play it.
 */
class MenuSounds(
    private val output: () -> SoundOutput?,
    private val now: () -> Long,
) {
    /** On unless the viewer turns it off. */
    var on by mutableStateOf(true)
        internal set

    /** How loud, in percent, one of [VOLUMES] (AC-UX-29-4): apart from playback's volume, and from the device's. */
    var volume by mutableStateOf(DEFAULT_VOLUME)
        internal set

    val available: Boolean get() = output() != null

    private var lastAt = HashMap<MenuSound, Long>()
    private var anyAt = Long.MIN_VALUE / 2
    private var lastMoveAsked = Long.MIN_VALUE / 2

    fun play(sound: MenuSound) {
        if (!on) return
        val target = output() ?: return
        val time = now()
        val since = time - (lastAt[sound] ?: (Long.MIN_VALUE / 2))
        if (since < MIN_INTERVAL_MS.getValue(sound)) return
        // Moves that follow each other closely are heard further apart than a television's own way to its loudspeaker is long, so
        // that when they stop there is at most one tick still on that way, not a trail of them (B-345).
        val follows = time - lastMoveAsked < HELD_MS
        if (sound == MenuSound.MOVE) {
            lastMoveAsked = time
            if (follows && since < HELD_INTERVAL_MS) return
        }
        // One thing at a time: a tick beside the sound of a page opening says nothing.
        if (sound == MenuSound.MOVE && time - anyAt < AFTER_ANOTHER_MS) return
        lastAt[sound] = time
        anyAt = time
        // A held direction: there, and soon hardly.
        val gain = (if (sound == MenuSound.MOVE && follows) HELD_GAIN else 1f) * volume / 100f
        runCatching { target.play(sound, MenuSoundDesign.pcm(sound), gain) }
    }

    companion object {
        /** The device setting the choice is kept in. */
        const val MENU_SOUNDS = "menu_sounds"

        /** The device setting the menu sounds' volume is kept in. */
        const val MENU_SOUNDS_VOLUME = "menu_sounds_volume"

        /** The steps of the menu sounds' volume, in percent; turning them off is the switch's. */
        val VOLUMES = listOf(20, 40, 60, 80, 100)
        const val DEFAULT_VOLUME = 100

        /** A stored volume read back: one of [VOLUMES], else the default. */
        fun volumeOf(stored: String?): Int = stored?.toIntOrNull()?.takeIf { it in VOLUMES } ?: DEFAULT_VOLUME

        val MIN_INTERVAL_MS = mapOf(MenuSound.MOVE to 90L, MenuSound.OPEN to 120L, MenuSound.CLOSE to 120L, MenuSound.CONFIRM to 120L, MenuSound.REFUSED to 500L)
        const val AFTER_ANOTHER_MS = 60L
        const val HELD_MS = 260L

        /** Longer than what was measured on a television stick: 177 to 208 ms from a track's start to the loudspeaker (B-345). */
        const val HELD_INTERVAL_MS = 200L
        const val HELD_GAIN = 0.45f
    }
}
