package dev.reflux.desktop

import dev.reflux.core.playback.PlayerStatus
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.playback.mpv.MpvPlayer
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.io.File
import java.nio.file.Files
import java.nio.file.Path
import kotlin.io.path.createDirectories
import kotlin.math.log10
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * B2-002: whether sound is heard through a whole playback on this machine: at the start, after pauses, seeks, a stop and another
 * start, and from one film to one with other channels. Heard means measured: what PipeWire's default output plays is recorded
 * from its monitor (`pw-record`) and its level taken, which a muted output has too. On request only: `REFLUX_AUDIO_WALK` names a
 * folder of films (each with a tone); `REFLUX_AUDIO_ROUNDS` (3) how often. What the engine says of its output is in the output.
 */
class AudioWalkTest {
    private val films: Path? = System.getenv("REFLUX_AUDIO_WALK")?.let(Path::of)

    /** The level of 1.5 s of what the default output plays, in dBFS; about -100 for silence. */
    private fun level(): Double {
        val file = File.createTempFile("reflux-monitor", ".wav").also { it.deleteOnExit() }
        val process = ProcessBuilder("pw-record", "-P", "{ stream.capture.sink=true }", "--rate", "48000", "--channels", "2", "--format", "s16", file.path).redirectErrorStream(true).start()
        Thread.sleep(1_900)
        ProcessBuilder("kill", "-INT", process.pid().toString()).start().waitFor()
        process.waitFor()
        val bytes = file.readBytes().drop(44).toByteArray()
        file.delete()
        // The first moments of a recording are before its stream is connected.
        val samples = (bytes.size / 4 until bytes.size / 2 - 1).map { i -> ((bytes[i * 2].toInt() and 255) or (bytes[i * 2 + 1].toInt() shl 8)).toDouble() }
        val rms = if (samples.isEmpty()) 0.0 else sqrt(samples.sumOf { it * it } / samples.size)
        return 20 * log10((rms / 32768).coerceAtLeast(1e-5))
    }

    @Test
    fun soundIsHeardThroughout() {
        assumeTrue("audio walk not requested", windowTestsRequested && films != null)
        val root = Files.createTempDirectory("reflux-audio")
        val media = root.resolve("Media").createDirectories()
        val names = Files.list(films!!).use { list -> list.filter { it.toString().endsWith(".mkv") }.sorted().toList() }.map { film ->
            val title = film.fileName.toString().removeSuffix(".mkv").replaceFirstChar(Char::uppercase)
            Files.createSymbolicLink(media.resolve("Tone $title (2020)").createDirectories().resolve("Tone.$title.2020.mkv"), film)
            "Tone $title"
        }
        val environment = DesktopEnvironment(root.resolve("data"))
        media.addedOneAfterAnother()
        environment.addLocalFolder(media)
        runBlocking { environment.pipeline.refresh() }
        val shell = Shell(environment)
        val silent = ArrayList<String>()
        fun heard(step: String) {
            val engine = shell.ui { shell.app.playback }?.let { session ->
                runCatching { session.javaClass.getDeclaredField("player").apply { isAccessible = true }.get(session) as? MpvPlayer }.getOrNull()
            }
            fun said(name: String) = engine?.property(name) ?: "?"
            val db = level()
            println("sound: %-34s %6.1f dBFS  ao=%s device=%s in=%sch out=%sch@%s cache-underruns=%s drift=%s".format(step, db, said("current-ao"), said("audio-device"), said("audio-params/channel-count"), said("audio-out-params/channel-count"), said("audio-out-params/samplerate"), said("audio-underrun"), said("avsync")))
            if (db < -60) silent += step
        }
        try {
            shell.awaitShown("Recently Added")
            println("sound: nothing playing %.1f dBFS".format(level()))
            repeat(System.getenv("REFLUX_AUDIO_ROUNDS")?.toIntOrNull() ?: 3) { round ->
                for (name in names) {
                    val item = environment.library.movies().single { it.item.title == name }.item.id
                    shell.ui { shell.app.play(item, resume = false) }
                    shell.await("$name to play") { shell.app.playback?.let { it.entry?.item?.id == item && it.state.value.status == PlayerStatus.PLAYING && it.state.value.positionMs > 1_000 } == true }
                    heard("$round $name start")
                    shell.ui { shell.app.playback!!.handle(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }
                    Thread.sleep(1_500)
                    shell.ui { shell.app.playback!!.handle(dev.reflux.core.input.SemanticAction.PLAY_PAUSE) }
                    Thread.sleep(700)
                    heard("$round $name after a pause")
                    shell.ui { shell.app.playback!!.seekTo(30_000) }
                    shell.await("the seek") { (shell.app.playback?.state?.value?.positionMs ?: 0) > 30_300 }
                    heard("$round $name after a seek")
                    shell.ui { shell.app.playback!!.close() }
                    shell.await("closed") { shell.app.playback == null }
                }
            }
            println("sound: silent steps $silent")
            assertTrue(silent.isEmpty(), "silent: $silent")
        } finally {
            shell.close()
            root.toFile().deleteRecursively()
        }
    }
}
