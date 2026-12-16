package dev.reflux.android

import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

/**
 * An audition, not a check (B-217): plays today's open sound and candidates for its replacement through Reflux's own
 * [AndroidSounds], so they are heard on the device's own output at the menus' level, each named on screen first. Run only
 * when someone is listening: `am instrument -w -e class dev.reflux.android.SoundAuditionOnDeviceTest …`; `-e only B` plays
 * one candidate, `-e rounds 2` repeats the whole set.
 */
@RunWith(AndroidJUnit4::class)
class SoundAuditionOnDeviceTest {
    private class Tone(val from: Double, val to: Double, val level: Double, val decay: Double, val startMs: Int = 0)

    private class Candidate(val name: String, val words: String, val ms: Int, val peak: Double, val tones: List<Tone>)

    private val candidates = listOf(
        Candidate("A", "Soft pluck", 110, 0.036, listOf(Tone(659.3, 659.3, 1.0, 10.0), Tone(1_318.5, 1_318.5, 0.18, 16.0))),
        Candidate("B", "Two-note step", 140, 0.034, listOf(Tone(523.3, 523.3, 1.0, 14.0), Tone(784.0, 784.0, 1.0, 9.0, startMs = 55), Tone(3_136.0, 3_136.0, 0.05, 30.0, startMs = 55))),
        Candidate("C", "Muted bell", 150, 0.032, listOf(Tone(880.0, 880.0, 1.0, 8.0), Tone(2_428.8, 2_428.8, 0.07, 18.0))),
        Candidate("D", "Warm tap", 75, 0.040, listOf(Tone(392.0, 392.0, 1.0, 14.0), Tone(784.0, 784.0, 0.25, 18.0))),
        Candidate("E", "Short lift", 95, 0.036, listOf(Tone(523.3, 587.3, 1.0, 9.0), Tone(1_046.5, 1_174.7, 0.12, 14.0))),
    )

    @Test
    fun audition() {
        val args = InstrumentationRegistry.getArguments()
        val only = args.getString("only")
        val rounds = args.getString("rounds")?.toIntOrNull() ?: 1
        val sounds = AndroidSounds()
        try {
            show("Listen: today's sounds first")
            Thread.sleep(3_000)
            repeat(rounds) {
                if (only == null) {
                    hear(sounds, "Today: OPEN (the one to replace)", MenuSoundDesign.pcm(MenuSound.OPEN), MenuSound.OPEN)
                    hear(sounds, "Today: MOVE (kept)", MenuSoundDesign.pcm(MenuSound.MOVE), MenuSound.MOVE)
                    hear(sounds, "Today: BACK (kept)", MenuSoundDesign.pcm(MenuSound.CLOSE), MenuSound.CLOSE)
                }
                for (c in candidates.filter { only == null || it.name == only }) hear(sounds, "${c.name}: ${c.words}", make(c), MenuSound.OPEN)
            }
            show("Done")
            Thread.sleep(2_000)
        } finally {
            sounds.close()
        }
    }

    /** Named on screen, then three times a second apart, then the same next to a move, as it is met in use. */
    private fun hear(sounds: AndroidSounds, name: String, pcm: ShortArray, kind: MenuSound) {
        show(name)
        Thread.sleep(2_200)
        repeat(3) {
            sounds.play(kind, pcm, 1f)
            Thread.sleep(1_000)
        }
        if (kind == MenuSound.OPEN) {
            // Two moves, then the open sound, as when focus moves to a poster and it is chosen.
            sounds.play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 1f)
            Thread.sleep(300)
            sounds.play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 1f)
            Thread.sleep(450)
            sounds.play(kind, pcm, 1f)
            Thread.sleep(1_400)
        }
        Thread.sleep(800)
    }

    private fun show(text: String) {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        Handler(Looper.getMainLooper()).post { Toast.makeText(context, text, Toast.LENGTH_LONG).show() }
        println("audition: $text")
    }

    /** The same way of making a sound as [MenuSoundDesign]: soft tones, in over 4 ms and out over the last quarter. */
    private fun make(c: Candidate): ShortArray {
        val rate = MenuSoundDesign.RATE
        val samples = rate * c.ms / 1_000
        val wave = DoubleArray(samples)
        for (tone in c.tones) {
            val first = rate * tone.startMs / 1_000
            val length = samples - first
            var phase = 0.0
            val attack = rate * 4 / 1_000
            for (j in 0 until length) {
                val t = j.toDouble() / length
                phase += 2 * PI * tone.from * (tone.to / tone.from).pow(min(1.0, t * 2)) / rate
                val rise = if (j < attack) 0.5 - 0.5 * cos(PI * j / attack) else 1.0
                wave[first + j] += tone.level * rise * sin(phase) * exp(-tone.decay * t)
            }
        }
        for (i in 0 until samples) {
            val left = (samples - 1 - i).toDouble() / (samples / 4)
            wave[i] *= if (left < 1) 0.5 - 0.5 * cos(PI * left) else 1.0
        }
        val loudest = wave.maxOf { abs(it) }
        return ShortArray(samples) { (wave[it] / loudest * c.peak * Short.MAX_VALUE).toInt().toShort() }
    }
}
