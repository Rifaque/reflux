package dev.reflux.desktop

import java.net.InetAddress
import java.net.Socket
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** B-103: launching Reflux while it runs brings it forward and opens no second one. No window is made here. */
class SingleInstanceTest {
    private val directory: Path = Files.createTempDirectory("reflux-instance")
    private val open = mutableListOf<SingleInstance>()

    @AfterTest
    fun tearDown() {
        open.forEach { it.close() }
        directory.toFile().deleteRecursively()
    }

    private fun launch(patienceMs: Long = 3_000, at: Path = directory) = SingleInstance.launch(at, patienceMs, allowForeground = {})

    private fun first(at: Path = directory): SingleInstance =
        assertNotNull(assertIs<SingleInstance.Launch.Opens>(launch(at = at)).instance).also { open += it }

    private fun until(what: String, condition: () -> Boolean) {
        val end = System.nanoTime() + 5_000_000_000
        while (!condition()) { assertTrue(System.nanoTime() < end, "timed out waiting for $what"); Thread.sleep(10) }
    }

    @Test
    fun theSecondBringsTheFirstForwardAndDoesNotOpen() {
        val raised = AtomicInteger()
        first().onAsked { raised.incrementAndGet() }
        repeat(3) { n ->
            assertEquals(SingleInstance.Launch.Already, launch())
            until("the first to come forward") { raised.get() == n + 1 }
        }
    }

    @Test
    fun oneAskedBeforeItHasAWindowComesForwardWhenItHas() {
        val first = first()
        assertEquals(SingleInstance.Launch.Already, launch())
        val raised = AtomicInteger()
        first.onAsked { raised.incrementAndGet() }
        assertEquals(1, raised.get())
    }

    @Test
    fun manyAtOnceOpenOne() {
        val launches = java.util.Collections.synchronizedList(mutableListOf<SingleInstance.Launch>())
        List(12) { thread { launches += launch(10_000) } }.forEach { it.join() }
        open += launches.filterIsInstance<SingleInstance.Launch.Opens>().mapNotNull { it.instance }
        assertEquals(1, launches.count { it is SingleInstance.Launch.Opens })
        assertEquals(11, launches.count { it == SingleInstance.Launch.Already })
    }

    @Test
    fun oneThatIsClosingIsWaitedForAndThenOpens() {
        val first = first()
        first.onAsked { throw AssertionError("it is closing") }
        first.leaving()
        thread { Thread.sleep(700); first.close() }
        val began = System.nanoTime()
        open += assertNotNull(assertIs<SingleInstance.Launch.Opens>(launch(5_000)).instance)
        assertTrue((System.nanoTime() - began) / 1_000_000 >= 500, "it waited")
    }

    @Test
    fun oneThatDoesNotAnswerDoesNotKeepRefluxFromOpening() {
        first()
        // As a Reflux that lingers (B-101): the lock held, nobody listening.
        Files.writeString(directory.resolve("instance"), "1 00000000000000000000000000000000 1")
        val launched = assertIs<SingleInstance.Launch.Opens>(launch(800))
        assertNull(launched.instance)
        assertTrue("did not answer" in launched.why.orEmpty(), launched.why)
    }

    @Test
    fun whatAnEarlierOneLeftIsNothing() {
        Files.writeString(directory.resolve("instance"), "1 00000000000000000000000000000000 1")
        Files.writeString(directory.resolve("instance.lock"), "")
        first()
    }

    @Test
    fun aNoteThatMakesNoSenseIsNotBelieved() {
        first()
        for (note in listOf("", "x", "a b c", "99999999 s 1", "-1 s 1")) {
            Files.writeString(directory.resolve("instance"), note)
            assertIs<SingleInstance.Launch.Opens>(launch(300), "\"$note\"")
        }
    }

    @Test
    fun onlyWhoHasTheSecretIsHeard() {
        val raised = AtomicInteger()
        first().onAsked { raised.incrementAndGet() }
        val port = Files.readString(directory.resolve("instance")).split(' ')[0].toInt()
        Socket(InetAddress.getByName("127.0.0.1"), port).use { socket ->
            socket.soTimeout = 3_000
            socket.getOutputStream().apply { write("0".repeat(32).toByteArray()); flush() }
            assertEquals(-1, socket.getInputStream().read())
        }
        assertEquals(0, raised.get())
        // And someone who says nothing holds nobody up for long.
        Socket(InetAddress.getByName("127.0.0.1"), port).use { assertEquals(SingleInstance.Launch.Already, launch(5_000)) }
    }

    @Test
    fun anotherLibraryIsAnotherReflux() {
        first()
        first(at = directory.resolve("another"))
    }

    @Test
    fun aFolderThatTakesNoLockOpensAsBefore() {
        val file = Files.writeString(directory.resolve("a-file"), "")
        val launched = assertIs<SingleInstance.Launch.Opens>(launch(at = file.resolve("under")))
        assertNull(launched.instance)
        assertNotNull(launched.why)
    }

    /** Another process, as it really is: held while it lives, and free the moment it is killed. */
    @Test
    fun aProcessThatIsKilledLeavesTheWayFree() {
        val java = Path.of(System.getProperty("java.home"), "bin", "java").toString()
        val child = ProcessBuilder(java, "-cp", System.getProperty("java.class.path"), "dev.reflux.desktop.SingleInstanceTestHolder", directory.toString())
            .redirectErrorStream(true).start()
        try {
            assertEquals("held", child.inputStream.bufferedReader().readLine())
            assertEquals(SingleInstance.Launch.Already, launch())
        } finally {
            child.destroyForcibly().waitFor(10, TimeUnit.SECONDS)
        }
        first()
    }
}

/** Holds the folder it is given until it is ended. */
internal object SingleInstanceTestHolder {
    @JvmStatic
    fun main(args: Array<String>) {
        val launched = SingleInstance.launch(Path.of(args[0])) as SingleInstance.Launch.Opens
        println(if (launched.instance != null) "held" else "not held: ${launched.why}")
        Thread.sleep(60_000)
    }
}
