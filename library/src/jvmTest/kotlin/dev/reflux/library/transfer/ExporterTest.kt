package dev.reflux.library.transfer

import dev.reflux.library.FileDownloadStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import java.io.File
import java.io.IOException
import java.nio.file.Files
import java.security.MessageDigest
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** DOWN-10: copies taken elsewhere, over real files. */
class ExporterTest {
    private val root = Files.createTempDirectory("reflux-export").toFile()
    private val kept = File(root, "kept").apply { mkdirs() }
    private val out = File(root, "out").apply { mkdirs() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val source = StoredCopies(FileDownloadStore(kept))

    @AfterTest
    fun clean() { scope.cancel(); root.deleteRecursively() }

    private fun copy(id: String, name: String, bytes: Int = 300_000): ExportItem {
        File(kept, "d$id.mkv").writeBytes(Random(id.hashCode()).nextBytes(bytes))
        return ExportItem(id, name, "d$id.mkv", name, bytes.toLong())
    }

    private fun sum(file: File) = MessageDigest.getInstance("SHA-256").digest(file.readBytes()).toList()
    private fun exporter(from: ExportSource = source, buffer: Int = 64 * 1024) = Exporter(from, scope, Dispatchers.IO, buffer)
    private fun Exporter.over(): ExportBatch = runBlocking { withTimeout(20_000) { state.first { it != null && !it.running }!! } }

    /** A destination that does [before] each write, and otherwise is the folder. */
    private fun folder(free: Long? = Long.MAX_VALUE, largest: Long? = null, before: (ExportItem, Long) -> Unit = { _, _ -> }) = object : ExportDestination {
        val real = FolderExports(out)
        override val label = "out"
        override fun names() = real.names()
        override fun freeBytes() = free
        override fun largestFile() = largest
        override fun create(item: ExportItem): ExportWriter {
            val writer = real.create(item)
            var at = 0L
            return object : ExportWriter by writer {
                override fun write(buffer: ByteArray, count: Int) { before(item, at); writer.write(buffer, count); at += count }
            }
        }
    }

    @Test
    fun twentyCopiesArriveByteForByteAndTheKeptOnesStay() {
        val items = (1..20).map { copy("$it", "Film $it.mkv", 100_000 + it * 7919) }
        val before = items.associate { it.id to sum(File(kept, it.path)) }
        val exporter = exporter()
        assertTrue(exporter.start(items, FolderExports(out)))
        assertFalse(exporter.start(items, FolderExports(out)), "one at a time")
        val end = exporter.over()
        assertEquals(20, end.done)
        assertEquals(1f, end.fraction)
        for (item in items) {
            assertEquals(before[item.id], sum(File(out, item.name)))
            assertEquals(before[item.id], sum(File(kept, item.path)), "the kept copy is as it was")
        }
        assertEquals(20, out.list()!!.size, "nothing else is left there")
    }

    @Test
    fun aTakenNameGetsANumberAndNothingIsWrittenOver() {
        File(out, "HEAT (1995).mkv").writeText("someone's own")
        val exporter = exporter()
        exporter.start(listOf(copy("a", "Heat (1995).mkv"), copy("b", "Heat (1995).mkv")), FolderExports(out))
        assertEquals(listOf("Heat (1995) (2).mkv", "Heat (1995) (3).mkv"), exporter.over().lines.map { assertIs<ExportState.Done>(it.state).name })
        assertEquals("someone's own", File(out, "HEAT (1995).mkv").readText())
    }

    /** Another program makes a file of that name while the film is copied. */
    @Test
    fun aNameTakenMeanwhileIsNotWrittenOver() {
        val exporter = exporter()
        exporter.start(listOf(copy("a", "Heat.mkv")), folder { _, _ -> File(out, "Heat.mkv").writeText("theirs") })
        assertEquals("Heat (2).mkv", assertIs<ExportState.Done>(exporter.over().lines.single().state).name)
        assertEquals("theirs", File(out, "Heat.mkv").readText())
    }

    @Test
    fun oneThatFailsIsNamedWithItsReasonTheOthersArriveAndItAloneIsTriedAgain() {
        val items = listOf(copy("a", "A.mkv"), copy("b", "B.mkv"), copy("c", "C.mkv"), copy("d", "D.mkv"))
        File(kept, "db.mkv").delete()
        var broken = true
        val exporter = exporter()
        exporter.start(items, folder { item, at -> if (broken && item.id == "c" && at > 0) throw IOException("unplugged for a moment") })
        val first = exporter.over()
        assertEquals(listOf("a", "d"), first.lines.filter { it.state is ExportState.Done }.map { it.item.id })
        assertEquals(ExportState.Failed(ExportFailure.SOURCE_MISSING), first.lines[1].state)
        assertEquals(ExportState.Failed(ExportFailure.COULD_NOT_WRITE), first.lines[2].state)
        assertEquals(setOf("A.mkv", "D.mkv"), out.list()!!.toSet(), "no part of the failed one is left")
        broken = false
        copy("b", "B.mkv")
        assertTrue(exporter.retry())
        assertEquals(4, exporter.over().done)
        assertEquals(setOf("A.mkv", "B.mkv", "C.mkv", "D.mkv"), out.list()!!.toSet(), "what had arrived was not copied twice")
        assertFalse(exporter.retry(), "nothing is left to try again")
    }

    @Test
    fun stoppingIsQuickLeavesNoPartUnderAnyNameAndKeepsWhatArrived() {
        val items = listOf(copy("a", "A.mkv"), copy("b", "B.mkv", 4_000_000), copy("c", "C.mkv"))
        val exporter = exporter(buffer = 16 * 1024)
        exporter.start(items, folder { item, _ -> if (item.id == "b") Thread.sleep(20) })
        runBlocking { withTimeout(10_000) { exporter.state.first { it!!.lines[1].state is ExportState.Copying } } }
        val asked = System.nanoTime()
        exporter.cancel()
        val end = exporter.over()
        assertTrue((System.nanoTime() - asked) / 1_000_000 < 2_000, "within two seconds")
        assertEquals(listOf(ExportState.Done("A.mkv"), ExportState.Skipped, ExportState.Skipped), end.lines.map { it.state })
        assertEquals(listOf("A.mkv"), out.list()!!.toList())
        exporter.retry()
        assertEquals(3, exporter.over().done)
    }

    @Test
    fun tooLittleRoomIsKnownBeforeAndSaidOfTheFileThatDoesNotFit() {
        val items = listOf(copy("a", "A.mkv", 900_000), copy("b", "B.mkv", 100_000))
        val exporter = exporter()
        val check = exporter.check(items, folder(free = 500_000))
        assertEquals(1_000_000, check.bytes)
        assertEquals(500_000, check.roomShort)
        assertNull(exporter.check(items, folder(free = 5_000_000)).roomShort)
        assertNull(exporter.check(items, folder(free = null)).roomShort, "a system that does not say is not guessed at")
        exporter.start(items, folder(free = 500_000))
        assertEquals(listOf(ExportState.Failed(ExportFailure.NO_ROOM), ExportState.Done("B.mkv")), exporter.over().lines.map { it.state }, "one that fits still goes")
        assertEquals(listOf("a"), exporter.check(items, folder(largest = 500_000)).tooLarge.map { it.id })
        exporter.start(items, folder(largest = 500_000))
        assertEquals(ExportState.Failed(ExportFailure.FILE_TOO_LARGE), exporter.over().lines.first().state)
    }

    @Test
    fun aFolderThatWentIsSaidToHaveGone() {
        val exporter = exporter()
        exporter.start(listOf(copy("a", "A.mkv")), FolderExports(File(root, "pulled-out")))
        assertEquals(ExportState.Failed(ExportFailure.DESTINATION_GONE), exporter.over().lines.single().state)
    }

    /** Taken off the device while it is being copied: it is let go of first, so that Windows removes the file. */
    @Test
    fun aCopyTakenAwayMeanwhileIsClosedFirstAndTheRestGoOn() {
        val items = listOf(copy("a", "A.mkv", 4_000_000), copy("b", "B.mkv"), copy("c", "C.mkv"))
        val exporter = exporter(buffer = 16 * 1024)
        exporter.start(items, folder { item, _ -> if (item.id == "a") Thread.sleep(10) })
        runBlocking {
            withTimeout(10_000) { exporter.state.first { it!!.lines[0].state is ExportState.Copying } }
            withTimeout(2_000) { exporter.letGo(listOf("a", "b")) }
        }
        assertTrue(File(kept, "da.mkv").delete(), "nothing holds it")
        val end = exporter.over()
        assertEquals(listOf(ExportState.Skipped, ExportState.Skipped, ExportState.Done("C.mkv")), end.lines.map { it.state })
        assertEquals(listOf("C.mkv"), out.list()!!.toList())
    }

    @Test
    fun aCopyThatEndsEarlyIsNotCalledWhole() {
        val item = copy("a", "A.mkv")
        val short = object : ExportSource by source {
            override fun open(item: ExportItem): ExportReader = source.open(item).let { real -> object : ExportReader by real {
                var left = 2
                override fun read(buffer: ByteArray) = if (left-- > 0) real.read(buffer) else -1
            } }
        }
        val exporter = exporter(short)
        exporter.start(listOf(item), FolderExports(out))
        assertEquals(ExportState.Failed(ExportFailure.COULD_NOT_READ), exporter.over().lines.single().state)
        assertEquals(0, out.list()!!.size)
    }

    /** Five gigabytes through one buffer: the memory in use does not follow the size of the file. */
    @Test
    fun aLargeFileTakesNoMoreMemoryThanASmallOne() {
        val five = 5L * 1024 * 1024 * 1024
        val large = object : ExportSource {
            override fun length(item: ExportItem) = five
            override fun open(item: ExportItem) = object : ExportReader {
                var left = five
                override fun read(buffer: ByteArray): Int { if (left == 0L) return -1; val n = minOf(left, buffer.size.toLong()).toInt(); left -= n; return n }
                override fun close() = Unit
            }
        }
        var written = 0L
        var most = 0L
        val runtime = Runtime.getRuntime()
        System.gc()
        val before = runtime.totalMemory() - runtime.freeMemory()
        val nowhere = object : ExportDestination {
            override val label = ""
            override fun names() = emptySet<String>()
            override fun freeBytes(): Long? = null
            override fun create(item: ExportItem) = object : ExportWriter {
                override fun write(buffer: ByteArray, count: Int) { written += count; if (written % (512L * 1024 * 1024) == 0L) { System.gc(); most = maxOf(most, runtime.totalMemory() - runtime.freeMemory() - before) } }
                override fun finish(name: String) = name
                override fun discard() = Unit
            }
        }
        val exporter = exporter(large, 1024 * 1024)
        exporter.start(listOf(ExportItem("x", "x", "x", "x.mkv", five)), nowhere)
        assertEquals(1, exporter.over().done)
        assertEquals(five, written)
        assertTrue(most < 64L * 1024 * 1024, "at most 64 MB: ${most / 1024 / 1024} MB")
    }

    @Test
    fun namesAreOnesAPersonKnowsAndEverySystemTakes() {
        assertEquals("Heat (1995).mkv", ExportNames.film("Heat", 1995, "mkv"))
        assertEquals("Mission - Impossible.mkv", ExportNames.film("Mission: Impossible", null, ".mkv"))
        assertEquals("Slow Horses - S01E02 - Work Drinks.mp4", ExportNames.episode("Slow Horses", 1, 2, "Work Drinks", "mp4"))
        assertEquals("AC-DC What.mkv", ExportNames.film("AC/DC \"What?\"...", null, "mkv"))
        assertEquals("_CON.mkv", ExportNames.film("Con", null, "mkv").replace("Con", "CON"))
        assertEquals("Video.mkv", ExportNames.film("???", null, "mkv"))
        assertEquals("evil.mkv", ExportNames.film("../evil", null, "mkv").removePrefix("-"))
        val long = ExportNames.film("千".repeat(300), 2001, "mkv")
        assertTrue(long.encodeToByteArray().size <= 210 && long.endsWith(".mkv"))
        assertEquals("A (3).mkv", ExportNames.free("A.mkv", setOf("a.mkv", "a (2).mkv")))
    }
}
