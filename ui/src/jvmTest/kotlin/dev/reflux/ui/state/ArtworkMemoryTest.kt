package dev.reflux.ui.state

import androidx.compose.ui.graphics.ImageBitmap
import dev.reflux.core.model.ArtworkLocator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/** What is kept decoded, and in which order pictures are read (B-340). */
@OptIn(ExperimentalCoroutinesApi::class)
class ArtworkMemoryTest {
    private val decoded = mutableListOf<String>()
    private val fetched = mutableListOf<String>()
    private val onDevice = mutableSetOf<String>()
    private val broken = mutableSetOf<String>()
    private val gates = HashMap<String, CompletableDeferred<Unit>>()
    private var time = 0L

    private fun at(name: String) = ArtworkLocator.Remote(name)
    private val ArtworkLocator.name get() = (this as ArtworkLocator.Remote).url

    /** Pictures are 10 by 10, 400 bytes each. What is not on the device waits at its gate, if it has one. */
    private fun TestScope.memory(pictures: Int = 100, atOnce: Int = 2) = ArtworkMemory(
        backgroundScope, budgetBytes = pictures * 400L, atOnce = atOnce,
        kept = { it.name.takeIf { name -> name in onDevice } },
        fetch = { locator ->
            fetched += locator.name
            gates[locator.name]?.await()
            locator.name.takeIf { it !in broken }
        },
        decode = { name, width -> decoded += "$name@$width"; ImageBitmap(10, 10) },
        now = { time },
    )

    @Test
    fun oneShownBeforeIsThereAtOnceAndNotDecodedAgain() = runTest {
        onDevice += "a"
        val memory = memory()
        val first = assertNotNull(memory.load(at("a"), 160))
        assertSame(first, memory.cached(at("a"), 160))
        assertSame(first, memory.load(at("a"), 160))
        assertEquals(listOf("a@160"), decoded)
    }

    @Test
    fun askedForTwiceAtOnceItIsReadOnce() = runTest {
        gates["a"] = CompletableDeferred()
        val memory = memory()
        val asked = List(3) { async { memory.load(at("a"), 160) } }
        runCurrent()
        gates.getValue("a").complete(Unit)
        val images = asked.map { it.await() }
        assertTrue(images.all { it != null && it === images[0] })
        assertEquals(listOf("a"), fetched)
        assertEquals(1, decoded.size)
    }

    @Test
    fun whatIsShownIsReadBeforeWhatIsOnlyExpected() = runTest {
        onDevice += listOf("a", "b", "c", "shown")
        val memory = memory(atOnce = 1)
        listOf("a", "b", "c").forEach { launch { memory.prepare(at(it), 160) } }
        launch { memory.load(at("shown"), 160) }
        // The first was begun when it was asked for; the shown one overtakes the rest.
        runCurrent()
        assertTrue(decoded.indexOf("shown@160") <= 1, "$decoded")
        assertEquals(4, decoded.size)
    }

    @Test
    fun oneNobodyWaitsForIsNotBegunAndOneThatWasBegunIsKept() = runTest {
        gates["slow"] = CompletableDeferred()
        val memory = memory(atOnce = 1)
        val left = launch { memory.load(at("slow"), 160) }
        runCurrent()
        left.cancel()
        runCurrent()
        assertNull(memory.cached(at("slow"), 160))
        gates.getValue("slow").complete(Unit)
        runCurrent()
        assertNotNull(memory.cached(at("slow"), 160), "scrolled past while it came, and there on the way back")

        // Four downloads run at once; a fifth whose card has gone is never begun.
        val names = (1..5).map { "n$it" }
        names.forEach { gates[it] = CompletableDeferred() }
        val jobs = names.map { launch { memory.load(at(it), 160) } }
        runCurrent()
        jobs.last().cancel()
        runCurrent()
        names.forEach { gates.getValue(it).complete(Unit) }
        runCurrent()
        assertFalse("n5" in fetched, "$fetched")
        assertNotNull(memory.load(at("n5"), 160), "asked for again it comes")
    }

    @Test
    fun aSlowDownloadHoldsUpNoPictureThatIsOnTheDevice() = runTest {
        val slow = (1..8).map { "s$it" }.onEach { gates[it] = CompletableDeferred() }
        onDevice += "here"
        val memory = memory(atOnce = 2)
        slow.forEach { backgroundScope.launch { memory.load(at(it), 160) } }
        runCurrent()
        val here = async { memory.load(at("here"), 160) }
        runCurrent()
        assertTrue(here.isCompleted)
        assertNotNull(here.await())
    }

    @Test
    fun theOldestGoesWhenItIsFullAndAnotherSizeStandsIn() = runTest {
        onDevice += listOf("a", "b", "c", "d")
        val memory = memory(pictures = 3)
        memory.load(at("a"), 160)
        memory.load(at("b"), 160)
        memory.load(at("a"), 320)
        assertEquals(3 to 1200L, memory.held())
        assertNotNull(memory.cached(at("a"), 160)) // used again: b is now the oldest
        memory.load(at("c"), 160)
        assertNull(memory.cached(at("b"), 160))
        assertNull(memory.nearest(at("b"), 160), "nothing of it is left")
        assertSame(memory.cached(at("a"), 320), memory.nearest(at("a"), 200), "the next larger")
        assertSame(memory.cached(at("a"), 320), memory.nearest(at("a"), 640), "else the largest")
        memory.giveUp()
        assertEquals(0 to 0L, memory.held())
        assertNull(memory.nearest(at("a"), 160))
    }

    @Test
    fun whatCouldNotBeHadIsKnownForAWhileAndNotPreparedAgain() = runTest {
        broken += "gone"
        val memory = memory()
        assertFalse(memory.unavailable(at("gone")))
        assertNull(memory.load(at("gone"), 160))
        assertTrue(memory.unavailable(at("gone")))
        memory.prepare(at("gone"), 160)
        assertEquals(1, fetched.size)
        time += 61_000
        assertFalse(memory.unavailable(at("gone")), "and tried again later")
    }
}
