package dev.reflux.desktop

import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import dev.reflux.ui.state.SoundOutput
import dev.reflux.ui.state.SoundQueue
import dev.reflux.ui.state.SoundRequest
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.thread

/**
 * Menu sounds on a desktop (F-007), through Java's own sound: a line of the default device, opened with the first sound,
 * written to on a thread of its own, and let go soon after the last, so that Reflux holds no device while it is quiet. Without
 * a device (none, or held by another program) sounds are dropped, and it is tried again a while later.
 */
internal class DesktopSounds(private val open: () -> SourceDataLine = ::defaultLine, private val lateMs: Long = LATE_MS) : SoundOutput, AutoCloseable {
    private val lock = Object()
    private val waiting = SoundQueue({ now() }, moveStaleMs = lateMs, keepStaleMs = lateMs * 3)
    @Volatile private var closed = false
    @Volatile private var silentUntil = 0L
    private var worker: Thread? = null

    override fun play(sound: MenuSound, pcm: ShortArray, gain: Float) {
        if (closed || now() < silentUntil) return
        // What cannot be played now is not played late: only the newest move waits, the rest are few, and what is too old is dropped.
        synchronized(lock) {
            waiting.offer(sound, pcm, gain)
            if (worker == null) worker = thread(name = "reflux-menu-sounds", isDaemon = true, block = ::run)
            lock.notifyAll()
        }
    }

    private fun run() {
        var line: SourceDataLine? = null
        try {
            while (!closed) {
                val request = awaitNext() ?: run {
                    // Quiet: the device is let go. What is asked for meanwhile is this thread's still, until it has been seen
                    // to go: a sound was left waiting for a thread that had stopped listening, and the next kept out by it.
                    line?.drain()
                    line?.close()
                    line = null
                    if (synchronized(lock) { waiting.isEmpty.also { if (it) worker = null } }) return
                    null
                } ?: continue
                val to = line ?: open().also { line = it }
                // A device slow to open (a wireless one) has made this one late: it is open for the next.
                if (request.sound == MenuSound.MOVE && now() - request.at > lateMs * 2) continue
                val next = bytes(request)
                to.write(next, 0, next.size)
            }
        } catch (_: Throwable) {
            // No device, none of Java's sound on this system, or it went away: quiet for a while. Reported nowhere, since nothing the viewer asked for failed.
            silentUntil = now() + RETRY_MS
        } finally {
            runCatching { line?.close() }
            synchronized(lock) {
                if (worker === Thread.currentThread()) {
                    worker = null
                    while (waiting.poll() != null) Unit
                }
            }
        }
    }

    /** The next to play, waiting up to [IDLE_MS] for one; null when it stayed quiet. */
    private fun awaitNext(): SoundRequest? = synchronized(lock) {
        val end = now() + IDLE_MS
        while (!closed) {
            waiting.poll()?.let { return it }
            val left = end - now()
            if (left <= 0) break
            lock.wait(left)
        }
        null
    }

    private fun bytes(request: SoundRequest): ByteArray {
        val pcm = request.pcm
        val bytes = ByteArray(pcm.size * 2)
        for (i in pcm.indices) {
            val sample = (pcm[i] * request.gain).toInt()
            bytes[i * 2] = sample.toByte()
            bytes[i * 2 + 1] = (sample shr 8).toByte()
        }
        return bytes
    }

    override fun close() {
        closed = true
        worker?.interrupt()
    }

    private companion object {
        const val IDLE_MS = 800L
        const val LATE_MS = 150L

        fun now() = System.nanoTime() / 1_000_000
        const val RETRY_MS = 30_000L

        fun defaultLine(): SourceDataLine {
            val format = AudioFormat(MenuSoundDesign.RATE.toFloat(), 16, 1, true, false)
            return AudioSystem.getSourceDataLine(format).apply {
                open(format, MenuSoundDesign.RATE * 2 / 20)
                start()
            }
        }
    }
}
