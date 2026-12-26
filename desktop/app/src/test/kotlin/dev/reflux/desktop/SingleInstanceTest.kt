package dev.reflux.desktop

import java.net.InetAddress
import java.net.Socket
import java.nio.file.Files
import java.nio.file.Path
import java.util.concurrent.CountDownLatch
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * B-103: launching Reflux while it runs brings it forward and opens no second one. No window is made here: the thread a
 * window would be on is each test's own. What is between processes is asked of processes ([Other], [SingleInstanceTestProcess]).
 */
class SingleInstanceTest {
    private val directory: Path = Files.createTempDirectory("reflux-instance")
    private val open = mutableListOf<SingleInstance>()
    private val processes = mutableListOf<Other>()
    private val place = SingleInstance.Place("this-computer", "this-session")

    @AfterTest
    fun tearDown() {
        processes.forEach { it.end() }
        open.forEach { it.close() }
        directory.toFile().deleteRecursively()
    }

    private fun launch(patienceMs: Long = 3_000, startingPatienceMs: Long = patienceMs, at: Path = directory, here: SingleInstance.Place = place) =
        SingleInstance.launch(at, patienceMs, startingPatienceMs, here, allowForeground = {})

    private fun first(at: Path = directory): SingleInstance =
        assertNotNull(assertIs<SingleInstance.Launch.Opens>(launch(at = at)).instance).also { open += it }

    /** The same, with a window: its thread is whichever hands it the request. */
    private fun firstWithAWindow(raise: () -> Unit = {}): SingleInstance = first().also { it.onAsked({ it.run() }, raise) }

    private fun assertOpensAsWell(launched: SingleInstance.Launch, why: String) {
        val opens = assertIs<SingleInstance.Launch.Opens>(launched)
        assertNull(opens.instance)
        assertTrue(why in opens.why.orEmpty(), "\"${opens.why}\" should say \"$why\"")
    }

    private fun port() = Files.readString(directory.resolve("instance")).split(' ')[0].toInt()

    /** Windows refuses a connection while as many wait as may; on a busy computer that is asked again, as a launch does (B-309). */
    private fun connect(): Socket {
        val until = System.nanoTime() + 5_000_000_000
        while (true) {
            try {
                return Socket(InetAddress.getByName("127.0.0.1"), port()).apply { soTimeout = 5_000 }
            } catch (e: java.net.ConnectException) {
                if (System.nanoTime() > until) throw e
                Thread.sleep(20)
            }
        }
    }

    private fun secret() = Files.readString(directory.resolve("instance")).split(' ')[1]

    /** B-160: a window brought forward gets its focus back only where nothing in it has the focus; nothing that has it is moved. */
    @Test
    fun focusIsRestoredOnlyWhereNothingHasIt() {
        val field = javax.swing.JTextField()
        assertTrue(shouldRestoreFocus(windowFocused = true, focusOwner = null, ownerShowing = true))
        assertFalse(shouldRestoreFocus(windowFocused = true, focusOwner = field, ownerShowing = true), "something has the focus")
        assertFalse(shouldRestoreFocus(windowFocused = false, focusOwner = null, ownerShowing = true), "a dialog or another window has it")
        assertFalse(shouldRestoreFocus(windowFocused = true, focusOwner = null, ownerShowing = false), "the part is no longer shown")
    }

    @Test
    fun theSecondBringsTheFirstForwardAndDoesNotOpen() {
        val raised = AtomicInteger()
        firstWithAWindow { raised.incrementAndGet() }
        repeat(3) { n ->
            assertEquals(SingleInstance.Launch.Already, launch())
            assertEquals(n + 1, raised.get(), "it had come forward when the second was told so")
        }
    }

    /** N3: one that answers and has no window yet is waited for, and the second ends only once there is something to see. */
    @Test
    fun oneAskedBeforeItHasAWindowIsWaitedForAndComesForward() {
        val first = first()
        val raised = AtomicInteger()
        thread { Thread.sleep(700); first.onAsked({ it.run() }) { raised.incrementAndGet() } }
        val began = System.nanoTime()
        assertEquals(SingleInstance.Launch.Already, launch(10_000))
        assertTrue((System.nanoTime() - began) / 1_000_000 >= 600, "it waited for the window")
        assertEquals(1, raised.get())
    }

    /** N3: and one that never has a window (a start that hangs) does not keep Reflux from opening, though it answers. */
    @Test
    fun oneThatNeverHasAWindowDoesNotKeepRefluxFromOpening() {
        first()
        assertOpensAsWell(launch(300, startingPatienceMs = 900), "still starting")
    }

    /** M1: it holds the lock and answers, and the thread its window is on does not: the second opens, and nothing ends silently. */
    @Test
    fun oneWhoseWindowIsStuckDoesNotKeepRefluxFromOpening() {
        val stuck = CountDownLatch(1)
        val raised = AtomicInteger()
        val ui = LinkedBlockingQueue<Runnable>()
        val instance = first()
        instance.onAsked({ ui.put(it) }) { raised.incrementAndGet() }
        assertOpensAsWell(launch(1_000), "stuck")
        assertEquals(0, raised.get())
        // Well again: it comes forward, and the next launch finds it so.
        thread(isDaemon = true) { while (!stuck.await(0, TimeUnit.MILLISECONDS)) ui.take().run() }
        assertEquals(SingleInstance.Launch.Already, launch())
        assertTrue(raised.get() >= 1)
        stuck.countDown()
    }

    /** A slow start, and then the first frame, which takes a while: it was only just still starting, and is not given up on (V2). */
    @Test
    fun oneThatIsBusyWithItsFirstFrameAfterASlowStartIsWaitedFor() {
        val ui = LinkedBlockingQueue<Runnable>()
        val first = first()
        thread(isDaemon = true) {
            Thread.sleep(2_500)
            first.onAsked({ ui.put(it) }) { }
            Thread.sleep(2_500)
            while (true) ui.take().run()
        }
        // Longer starting than one that is stuck is waited for, and then not answering for a look.
        assertEquals(SingleInstance.Launch.Already, launch(patienceMs = 4_000, startingPatienceMs = 20_000))
    }

    /** Stuck for a moment is not stuck: it is asked again for as long as Reflux has patience. */
    @Test
    fun oneThatIsStuckForAMomentIsAskedAgain() {
        val ui = LinkedBlockingQueue<Runnable>()
        val instance = first()
        instance.onAsked({ ui.put(it) }) { }
        thread(isDaemon = true) { Thread.sleep(3_000); while (true) ui.take().run() }
        assertEquals(SingleInstance.Launch.Already, launch(10_000))
    }

    @Test
    fun oneThatIsClosingIsWaitedForAndThenOpens() {
        val first = firstWithAWindow { throw AssertionError("it is closing") }
        first.leaving()
        thread { Thread.sleep(700); first.close() }
        val began = System.nanoTime()
        open += assertNotNull(assertIs<SingleInstance.Launch.Opens>(launch(5_000)).instance)
        assertTrue((System.nanoTime() - began) / 1_000_000 >= 500, "it waited")
    }

    /** One that begins to close while it is asked is not said to have come forward. */
    @Test
    fun oneThatBeginsToCloseAsItIsAskedIsWaitedFor() {
        val first = first()
        first.onAsked({ it.run() }) { first.leaving(); thread { Thread.sleep(300); first.close() } }
        open += assertNotNull(assertIs<SingleInstance.Launch.Opens>(launch(5_000)).instance)
    }

    @Test
    fun oneThatDoesNotAnswerDoesNotKeepRefluxFromOpening() {
        first()
        // As a Reflux that lingers (B-101): the lock held, nobody listening.
        Files.writeString(directory.resolve("instance"), "1 00000000000000000000000000000000 1")
        assertOpensAsWell(launch(800), "did not answer")
    }

    @Test
    fun whatAnEarlierOneLeftIsNothing() {
        Files.writeString(directory.resolve("instance"), "1 00000000000000000000000000000000 1 elsewhere elsewhere")
        Files.writeString(directory.resolve("instance.lock"), "")
        first()
    }

    @Test
    fun aNoteThatMakesNoSenseIsNotBelieved() {
        first()
        for (note in listOf("", "x", "a b c", "99999999 s 1", "-1 s 1", "1 s x this-computer this-session")) {
            Files.writeString(directory.resolve("instance"), note)
            assertOpensAsWell(launch(300), "did not answer")
        }
    }

    /** L4: a library on a share that another computer has open, and one account in two sessions: at once, and said why. */
    @Test
    fun oneThatCannotComeForwardHereIsNotWaitedFor() {
        val raised = AtomicInteger()
        firstWithAWindow { raised.incrementAndGet() }
        for ((elsewhere, why) in listOf(place.copy(computer = "another") to "another computer", place.copy(session = "another") to "another session")) {
            val began = System.nanoTime()
            assertOpensAsWell(launch(10_000, here = elsewhere), why)
            assertTrue((System.nanoTime() - began) / 1_000_000 < 2_000, "it waited")
        }
        assertEquals(0, raised.get())
        assertEquals(SingleInstance.Launch.Already, launch())
    }

    /** What it writes of where it is names neither the computer nor the session. */
    @Test
    fun whereItIsIsKeptAsADigest() {
        assertTrue(Regex("[0-9a-f]{16}").matches(SingleInstance.Place.here.computer))
        assertTrue(Regex("[0-9a-f]{16}").matches(SingleInstance.Place.here.session))
        assertEquals(SingleInstance.Place.here, SingleInstance.Place.here)
    }

    @Test
    fun onlyWhoHasTheSecretIsHeard() {
        val raised = AtomicInteger()
        firstWithAWindow { raised.incrementAndGet() }
        connect().use { socket ->
            socket.getOutputStream().apply { write("0".repeat(32).toByteArray()); flush() }
            assertEquals(-1, socket.getInputStream().read())
        }
        // Less than it, and gone; more than it: the rest is not read, and what it says is only ever the same byte.
        connect().use { it.getOutputStream().apply { write("00".toByteArray()); flush() } }
        connect().use { socket ->
            socket.getOutputStream().apply { write("z".repeat(4_096).toByteArray()); flush() }
            assertTrue(runCatching { socket.getInputStream().read() }.getOrDefault(-1) == -1, "an oversized stranger is not answered")
        }
        assertEquals(0, raised.get())
    }

    /** L3: bytes now and then, half a message, or none: each is let go of within a second or so, and holds up nobody else. */
    @Test
    fun whoIsSlowHoldsNobodyUp() {
        firstWithAWindow()
        connect().use { slow ->
            val drip = thread(isDaemon = true) { runCatching { for (c in secret()) { slow.getOutputStream().apply { write(c.code); flush() }; Thread.sleep(400) } } }
            connect().use { half ->
                half.getOutputStream().apply { write(secret().take(8).toByteArray()); flush() }
                connect().use {
                    val began = System.nanoTime()
                    assertEquals(SingleInstance.Launch.Already, launch(5_000))
                    assertTrue((System.nanoTime() - began) / 1_000_000 < 1_000, "it waited for them")
                }
                assertEquals(-1, half.getInputStream().read(), "half a message is not an answer")
            }
            val began = System.nanoTime()
            assertTrue(runCatching { slow.getInputStream().read() }.getOrDefault(-1) == -1, "nor one drawn out")
            assertTrue((System.nanoTime() - began) / 1_000_000 < 3_000, "and it is let go of soon, not after a second a byte")
            drip.interrupt()
        }
    }

    /** L3: more than are answered at once: those turned away ask again, and the launch is still answered. */
    @Test
    fun manyWhoSayNothingDoNotKeepALaunchOut() {
        firstWithAWindow()
        val idle = List(12) { connect() }
        try {
            assertEquals(SingleInstance.Launch.Already, launch(5_000))
        } finally {
            idle.forEach { it.close() }
        }
    }

    /** SRC-08: a file the second launch is given reaches the first, which comes forward as it always did. */
    @Test
    fun aFileTheSecondLaunchIsGivenReachesTheFirst() {
        val raised = AtomicInteger()
        val first = firstWithAWindow { raised.incrementAndGet() }
        val opened = java.util.concurrent.CopyOnWriteArrayList<dev.reflux.core.intake.OpenTarget>()
        first.onOpened = { opened += it }
        val file = dev.reflux.core.intake.OpenTarget.LocalFile("/home/a/Videos/Heat (1995).mkv")
        assertEquals(SingleInstance.Launch.Already, SingleInstance.launch(directory, 3_000, 3_000, place, allowForeground = {}, open = file))
        assertEquals(listOf<dev.reflux.core.intake.OpenTarget>(file), opened)
        assertEquals(1, raised.get())
        // Without a file, nothing is opened, and the window still comes forward, without waiting for a request to be done.
        val began = System.nanoTime()
        assertEquals(SingleInstance.Launch.Already, launch())
        assertTrue((System.nanoTime() - began) / 1_000_000 < 1_000)
        assertEquals(1, opened.size)
        assertEquals(2, raised.get())
    }

    /** SRC-08, SEC-04 (AC-SRC-08-3): what is said to the hand-over is read again as hostile, whoever says it. */
    @Test
    fun aHostileRequestIsNotOpenedAndTheWindowStillComesForward() {
        val raised = AtomicInteger()
        val first = firstWithAWindow { raised.incrementAndGet() }
        val opened = java.util.concurrent.CopyOnWriteArrayList<dev.reflux.core.intake.OpenTarget>()
        first.onOpened = { opened += it }
        val hostile = listOf(
            "O\\\\server\\share\\a.mkv\n", "Ohttp://example.org/a.mkv\n", "O--script=evil.lua\n", "O/etc/passwd\n", "OC:\\a.exe\n", "O../a.mkv\n",
            "O" + "a".repeat(100_000) + "\n", "O/home/a/a.mkv\u0000\n", "O\n", "Ofile:///C:/a/b/../../c.mkv\n", "X/home/a/a.mkv\n", "O/home/a/a.mkv", "OOOO\n",
        )
        for (request in hostile) {
            connect().use { socket ->
                runCatching {
                    socket.getOutputStream().apply { write(secret().toByteArray() + request.toByteArray()); flush() }
                    socket.shutdownOutput()
                    assertEquals(1, socket.getInputStream().read(), request.take(30))
                }
            }
        }
        assertEquals(emptyList(), opened.toList())
        // One without the secret is not heard at all, whatever it asks.
        connect().use { socket ->
            socket.getOutputStream().apply { write(("0".repeat(32) + "O/home/a/a.mkv\n").toByteArray()); flush() }
            assertEquals(-1, socket.getInputStream().read())
        }
        assertEquals(emptyList(), opened.toList())
        // A valid one after all that is still opened.
        connect().use { socket ->
            socket.getOutputStream().apply { write(secret().toByteArray() + "O/home/a/a.mkv\n".toByteArray()); flush() }
            socket.shutdownOutput()
            assertEquals(1, socket.getInputStream().read())
        }
        assertEquals(listOf<dev.reflux.core.intake.OpenTarget>(dev.reflux.core.intake.OpenTarget.LocalFile("/home/a/a.mkv")), opened.toList())
    }

    /** SRC-08: a request that never ends does not hold the launch, nor the Reflux that listens. */
    @Test
    fun aRequestThatNeverEndsIsLetGoOf() {
        val first = firstWithAWindow()
        val opened = java.util.concurrent.CopyOnWriteArrayList<dev.reflux.core.intake.OpenTarget>()
        first.onOpened = { opened += it }
        connect().use { slow ->
            slow.getOutputStream().apply { write(secret().toByteArray() + "O/home/a/never".toByteArray()); flush() }
            val began = System.nanoTime()
            assertEquals(-1, runCatching { slow.getInputStream().read() }.getOrDefault(-1))
            assertTrue((System.nanoTime() - began) / 1_000_000 < 3_000)
        }
        assertEquals(SingleInstance.Launch.Already, launch())
        assertEquals(emptyList(), opened.toList())
    }

    /** L3: and none of them keeps it from closing. */
    @Test
    fun closingWaitsForNoClient() {
        val first = firstWithAWindow()
        connect().use {
            val began = System.nanoTime()
            first.close()
            assertTrue((System.nanoTime() - began) / 1_000_000 < 500)
        }
        first()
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

    // Between processes ----------------------------------------------------------------------------

    /** L5: processes started together, each a launch of its own: one opens and every other is told that it came forward. */
    @Test
    fun ofManyProcessesAtOnceOneOpens() {
        val launched = List(6) { process("window") }
        val said = launched.map { it.line(90) }
        assertEquals(1, said.count { it == "opens" }, "$said")
        assertEquals(5, said.count { it == "already" }, "$said")
        val opened = launched[said.indexOf("opens")]
        assertEquals("raised", opened.line(5))
        assertEquals(listOf(0, 0, 0, 0, 0), launched.filter { it !== opened }.map { it.ended(10) }, "and they ended")
    }

    /** While the first is still starting, and before it has a window. */
    @Test
    fun aProcessLaunchedWhileAnotherStartsEndsOnceItHasAWindow() {
        val first = process("late")
        assertEquals("opens", first.line(60))
        val second = process("window")
        assertEquals("already", second.line(60))
        assertEquals("raised", first.line(5))
    }

    /** M1, as it really is: another process whose window's thread is stuck, which answers all the same. */
    @Test
    fun aProcessThatIsStuckDoesNotKeepAnotherFromOpening() {
        val first = process("stuck")
        assertEquals("opens", first.line(60))
        assertOpensAsWell(launch(1_500, here = SingleInstance.Place.here), "stuck")
    }

    /** One that is closing, and takes its time about it. */
    @Test
    fun aProcessThatIsClosingIsWaitedFor() {
        val first = process("closing")
        assertEquals("opens", first.line(60))
        open += assertNotNull(assertIs<SingleInstance.Launch.Opens>(launch(20_000, here = SingleInstance.Place.here)).instance)
        assertEquals(0, first.ended(10))
    }

    /** Held while it lives, and free the moment it is killed. */
    @Test
    fun aProcessThatIsKilledLeavesTheWayFree() {
        val first = process("window")
        assertEquals("opens", first.line(60))
        assertEquals(SingleInstance.Launch.Already, launch(here = SingleInstance.Place.here))
        assertEquals("raised", first.line(5))
        first.end()
        first()
    }

    /** A process suspended whole (SIGSTOP) takes the connection, in the system's hands, and says nothing. Where there is such a thing. */
    @Test
    fun aProcessThatIsSuspendedDoesNotKeepAnotherFromOpening() {
        org.junit.Assume.assumeTrue("kill -STOP is needed", !System.getProperty("os.name").startsWith("Windows"))
        val first = process("window")
        assertEquals("opens", first.line(60))
        ProcessBuilder("kill", "-STOP", first.pid.toString()).start().waitFor()
        assertOpensAsWell(launch(1_500, here = SingleInstance.Place.here), "did not answer")
        ProcessBuilder("kill", "-CONT", first.pid.toString()).start().waitFor()
        assertEquals(SingleInstance.Launch.Already, launch(here = SingleInstance.Place.here))
    }

    private fun process(how: String) = Other(how, directory).also { processes += it }

    /** Another Java process that launches, and says what came of it a line at a time. */
    private class Other(how: String, directory: Path) {
        private val process = ProcessBuilder(
            Path.of(System.getProperty("java.home"), "bin", "java").toString(), "-Xmx64m", "-cp", System.getProperty("java.class.path"),
            "dev.reflux.desktop.SingleInstanceTestProcess", how, directory.toString(),
        ).redirectErrorStream(true).start()
        private val lines = LinkedBlockingQueue<String>()
        val pid: Long get() = process.pid()

        init {
            thread(isDaemon = true) { process.inputStream.bufferedReader().forEachLine(lines::put) }
        }

        fun line(seconds: Long): String? = lines.poll(seconds, TimeUnit.SECONDS)

        fun ended(seconds: Long): Int? = if (process.waitFor(seconds, TimeUnit.SECONDS)) process.exitValue() else null

        fun end() {
            process.destroyForcibly().waitFor(10, TimeUnit.SECONDS)
        }
    }
}

/** A launch in a process of its own, for a minute at most. */
internal object SingleInstanceTestProcess {
    @JvmStatic
    fun main(args: Array<String>) {
        val launched = SingleInstance.launch(Path.of(args[1]), patienceMs = 60_000, startingPatienceMs = 60_000, allowForeground = {})
        if (launched !is SingleInstance.Launch.Opens) {
            println("already")
            return
        }
        val instance = launched.instance ?: return println("opens as well: ${launched.why}")
        println("opens")
        when (args[0]) {
            "window" -> instance.onAsked({ it.run() }) { println("raised") }
            "late" -> { Thread.sleep(4_000); instance.onAsked({ it.run() }) { println("raised") } }
            "stuck" -> instance.onAsked({ }) { println("raised") }
            "closing" -> {
                instance.onAsked({ it.run() }) { println("raised") }
                instance.leaving()
                Thread.sleep(3_000)
                return
            }
        }
        Thread.sleep(60_000)
    }
}
