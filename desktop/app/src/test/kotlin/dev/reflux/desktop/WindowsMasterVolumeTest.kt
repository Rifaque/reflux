package dev.reflux.desktop

import dev.reflux.core.playback.MasterVolume
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull
import org.junit.Assume.assumeTrue
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** The Windows adapter against the real Core Audio: [readsWithoutWriting] only reads; [roundTrip] changes the system volume and is run on request. */
class WindowsMasterVolumeTest {
    private val windows = System.getProperty("os.name").startsWith("Windows")

    private fun adapter(said: MutableList<String>) = WindowsMasterVolume { said += it }

    /** Waits for the first reading, or null when the machine has no output device. */
    private fun first(volume: WindowsMasterVolume): MasterVolume? = runBlocking {
        withTimeoutOrNull(5000) { volume.volume.first { it != null } }
    }

    @Test
    fun readsWithoutWriting() {
        assumeTrue("Windows", windows)
        val said = mutableListOf<String>()
        val volume = adapter(said)
        try {
            val reading = first(volume)
            println("WindowsMasterVolume read: $reading, diagnostics $said")
            if (reading == null) {
                assertTrue(said.isEmpty() || said.size == 1, said.toString())
            } else {
                assertTrue(reading.level in 0..100)
                assertEquals(reading, volume.volume.value)
            }
            // A second adapter sees the same.
            val again = adapter(mutableListOf())
            try {
                assertEquals(reading, first(again))
            } finally {
                again.close()
            }
        } finally {
            volume.close()
        }
    }

    @Test
    fun writesAfterCloseDoNothing() {
        assumeTrue("Windows", windows)
        val volume = adapter(mutableListOf())
        volume.close()
        // Closed: it keeps its last reading and a write is ignored without throwing or touching the system.
        val before = volume.volume.value
        volume.setLevel(1)
        volume.setMuted(true)
        assertEquals(before, volume.volume.value)
    }

    @Test
    fun roundTrip() {
        assumeTrue("changes the system volume; run with -Preflux.masterVolumeTests=true", System.getProperty("reflux.masterVolumeTests") == "true")
        assumeTrue("Windows", windows)
        runRoundTrip { WindowsMasterVolume { println(it) } }
    }
}

/** Reads, moves by one, waits for the echo (which must not be an outside change), restores exactly, and toggles mute twice. Shared by the platforms' adapters. */
internal fun runRoundTrip(make: () -> dev.reflux.core.playback.SystemVolume) {
    val adapter = make()
    val outside = java.util.concurrent.CopyOnWriteArrayList<MasterVolume>()
    val collector = Thread { runBlocking { adapter.outsideChanges.collect { outside += it } } }.apply { isDaemon = true; start() }
    try {
        val original = runBlocking { withTimeoutOrNull(5000) { adapter.volume.first { it != null } } }
        assertNotNull(original, "the master volume could not be read")
        Thread.sleep(300)
        outside.clear()
        val moved = if (original.level >= 1) original.level - 1 else original.level + 1
        adapter.setLevel(moved)
        Thread.sleep(800)
        assertEquals(moved, adapter.volume.value?.level, "own write not seen")
        assertTrue(outside.isEmpty(), "own write reported as outside: $outside")
        adapter.setLevel(original.level)
        Thread.sleep(800)
        assertEquals(original.level, adapter.volume.value?.level, "level not restored")
        adapter.setMuted(!original.muted)
        Thread.sleep(800)
        assertEquals(!original.muted, adapter.volume.value?.muted)
        adapter.setMuted(original.muted)
        Thread.sleep(800)
        assertEquals(original, adapter.volume.value, "not restored")
        assertTrue(outside.isEmpty(), "own writes reported as outside: $outside")
    } finally {
        adapter.close()
    }
}
