package dev.reflux.desktop

import dev.reflux.ui.state.MenuSound
import dev.reflux.ui.state.MenuSoundDesign
import java.lang.reflect.Proxy
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import javax.sound.sampled.LineUnavailableException
import javax.sound.sampled.SourceDataLine
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Menu sounds on a desktop (F-007), on a device that makes none. */
class DesktopSoundsTest {
    /** A device that says what is done with it. [drain] is called as it is let go, on the sounds' own thread. */
    private class Device(private val drain: () -> Unit = {}, private val onWrite: (Int) -> Unit = {}) {
        /** Size and loudest sample of each write, in order. */
        val writes = java.util.concurrent.CopyOnWriteArrayList<Pair<Int, Int>>()
        val opened = AtomicInteger()
        val closed = AtomicInteger()
        val written = AtomicInteger()

        fun open(): SourceDataLine {
            opened.incrementAndGet()
            return Proxy.newProxyInstance(javaClass.classLoader, arrayOf(SourceDataLine::class.java)) { _, method, args ->
                when (method.name) {
                    "write" -> {
                        val bytes = args[0] as ByteArray
                        val peak = (0 until args[2] as Int step 2).maxOf { i -> kotlin.math.abs((bytes[i].toInt() and 0xff) or (bytes[i + 1].toInt() shl 8)) }
                        writes += (args[2] as Int) to peak
                        onWrite(written.get())
                        args[2].also { written.incrementAndGet() }
                    }
                    "drain" -> drain()
                    "close" -> closed.incrementAndGet().let { }
                    else -> null
                }
            } as SourceDataLine
        }
    }

    /** On a machine too busy to play it at once a sound is late, and dropped: not what is asked of it here. */
    private fun sounds(device: Device) = DesktopSounds(device::open, lateMs = 5_000)

    private fun DesktopSounds.move() = play(MenuSound.MOVE, MenuSoundDesign.pcm(MenuSound.MOVE), 1f)

    private fun until(what: String, condition: () -> Boolean) {
        val end = System.nanoTime() + 5_000_000_000
        while (!condition()) { assertTrue(System.nanoTime() < end, "timed out waiting for $what"); Thread.sleep(5) }
    }

    private fun threads() = Thread.getAllStackTraces().keys.count { it.name == "reflux-menu-sounds" && it.isAlive }

    @Test
    fun withoutADeviceItIsQuietAndTriedAgainLater() {
        val opened = AtomicInteger()
        DesktopSounds(open = { opened.incrementAndGet(); throw LineUnavailableException("none") }).use { sounds ->
            repeat(20) {
                sounds.move()
                Thread.sleep(20)
            }
            assertEquals(1, opened.get())
        }
    }

    /** N2: a sound asked for while the device is let go is heard, and so is the next. */
    @Test
    fun aSoundAskedForAsTheDeviceIsLetGoIsHeard() {
        val letting = CountDownLatch(1)
        val goOn = CountDownLatch(1)
        val device = Device(drain = { letting.countDown(); goOn.await(5, TimeUnit.SECONDS) })
        sounds(device).use { sounds ->
            sounds.move()
            until("the first") { device.written.get() == 1 }
            assertTrue(letting.await(5, TimeUnit.SECONDS), "the device is let go once it is quiet")
            sounds.move()
            goOn.countDown()
            until("the one asked for meanwhile") { device.written.get() == 2 }
            sounds.move()
            until("the one after it") { device.written.get() == 3 }
        }
    }

    /** A sound every time it goes quiet, and at every moment near it: none is lost, and no more than one thread plays them. */
    @Test
    fun aroundTheMomentItGoesQuietNoneIsLost() {
        val device = Device()
        sounds(device).use { sounds ->
            var asked = 0
            for (after in 792L..810L step 3) {
                sounds.move()
                asked++
                until("number $asked, after $after ms") { device.written.get() == asked }
                assertTrue(threads() <= 1)
                Thread.sleep(after)
            }
        }
        until("the thread to end") { threads() == 0 }
        assertEquals(device.opened.get(), device.closed.get(), "every device opened was let go")
    }

    /** Quiet for a while, it holds neither the device nor a thread; asked again, it plays. */
    @Test
    fun quietItHoldsNothing() {
        val device = Device()
        sounds(device).use { sounds ->
            repeat(3) { round ->
                sounds.move()
                until("the sound") { device.written.get() == round + 1 }
                until("the device to be let go") { device.closed.get() == round + 1 }
                until("the thread to end") { threads() == 0 }
            }
        }
    }

    @Test
    fun closedItPlaysNothing() {
        val device = Device()
        val sounds = DesktopSounds(device::open)
        sounds.close()
        sounds.move()
        Thread.sleep(100)
        assertEquals(0, device.opened.get())
    }

    private fun DesktopSounds.play(sound: MenuSound, gain: Float) = play(sound, MenuSoundDesign.pcm(sound), gain)

    /** A device that holds the first write until [release] is counted down: a slow one. */
    private fun slowDevice(entered: CountDownLatch, release: CountDownLatch) =
        Device(onWrite = { n -> if (n == 0) { entered.countDown(); release.await(5, TimeUnit.SECONDS) } })

    /** Moves asked for while one is being written: the newest is played after it, the ones between are not. */
    @Test
    fun aBurstOfMovesBehindASlowWriteLeavesOnlyTheNewest() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val device = slowDevice(entered, release)
        sounds(device).use { sounds ->
            sounds.play(MenuSound.MOVE, 0.1f)
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            sounds.play(MenuSound.MOVE, 0.2f)
            sounds.play(MenuSound.MOVE, 0.3f)
            sounds.play(MenuSound.MOVE, 0.4f)
            release.countDown()
            until("the first and the newest") { device.written.get() == 2 }
            Thread.sleep(150)
            assertEquals(2, device.written.get(), "nothing in between: ${device.writes}")
            val (first, last) = device.writes.map { it.second }
            assertTrue(last > first * 3, "the newest (0.4) after the first (0.1): ${device.writes}")
        }
    }

    /** A confirmation asked for behind a move is played, and the move it stood behind is not played beside it. */
    @Test
    fun aConfirmBehindMovesIsPlayedAndTheStaleMoveIsNot() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val device = slowDevice(entered, release)
        sounds(device).use { sounds ->
            sounds.play(MenuSound.MOVE, 1f)
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            sounds.play(MenuSound.MOVE, 1f)
            sounds.play(MenuSound.CONFIRM, 1f)
            release.countDown()
            until("the first and the confirm") { device.written.get() == 2 }
            Thread.sleep(150)
            assertEquals(listOf(MenuSoundDesign.pcm(MenuSound.MOVE).size * 2, MenuSoundDesign.pcm(MenuSound.CONFIRM).size * 2), device.writes.map { it.first })
        }
    }

    /** What waited longer than the ear forgives is not played at all. */
    @Test
    fun aMoveThatWaitedTooLongIsNotPlayed() {
        val entered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val device = slowDevice(entered, release)
        DesktopSounds(device::open, lateMs = 60).use { sounds ->
            sounds.play(MenuSound.MOVE, 1f)
            assertTrue(entered.await(5, TimeUnit.SECONDS))
            sounds.play(MenuSound.MOVE, 1f)
            Thread.sleep(250)
            release.countDown()
            Thread.sleep(250)
            assertEquals(1, device.written.get(), "late: ${device.writes}")
        }
    }
}
