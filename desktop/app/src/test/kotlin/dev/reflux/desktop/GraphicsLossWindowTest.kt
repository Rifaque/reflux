package dev.reflux.desktop

import org.junit.Assume.assumeTrue
import java.nio.file.Files
import java.util.concurrent.TimeUnit
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** B-061: Windows takes the graphics device away while the window changes its size, and the window goes on ([GraphicsLoss]). */
class GraphicsLossWindowTest {
    @Test
    fun theWindowOutlivesItsGraphicsDevice() {
        assumeTrue("window tests are not asked for", System.getProperty("reflux.windowTests") == "true")
        assumeTrue("Direct3D is Windows'", System.getProperty("os.name").startsWith("Windows"))
        val directory = Files.createTempDirectory("reflux-graphics-loss").toFile()
        try {
            val output = directory.resolve("output.txt")
            val arguments = directory.resolve("arguments.txt").apply { writeText("-cp \"${System.getProperty("java.class.path").replace('\\', '/')}\"") }
            val process = ProcessBuilder(
                "${System.getProperty("java.home")}/bin/java", "--enable-native-access=ALL-UNNAMED", "@$arguments", "dev.reflux.desktop.GraphicsLossMainKt", "protect", "close",
            ).directory(directory).redirectErrorStream(true).redirectOutput(output).start()
            val ended = process.waitFor(90, TimeUnit.SECONDS).also { if (!it) process.destroyForcibly().waitFor() }
            val said = output.readText()
            assertTrue(ended, said)
            assertTrue("before: " in said, "the window did not come up: $said")
            assumeTrue("Skiko does not draw with Direct3D here: $said", "before: DIRECT3D" in said)
            assertEquals(0, process.exitValue(), said)
            assertEquals(3, Regex("made anew").findAll(said).count(), said)
        } finally {
            directory.deleteRecursively()
        }
    }
}
