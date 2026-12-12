package dev.reflux.desktop.engine

import org.junit.Assume.assumeFalse
import java.io.IOException
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** How commands are run for the Secret Service: real processes, so on Linux and other systems with a POSIX shell. */
class ProcessRunnerTest {
    @BeforeTest
    fun posixOnly() {
        assumeFalse("needs sh and cat", System.getProperty("os.name").startsWith("Windows"))
    }

    private val runner = ProcessRunner { 5_000 }

    @Test
    fun whatIsGivenOnItsInputArrivesWhole() {
        listOf("line1=a\nline2=b\nline3=c", "naïve 日本語\n🎬", "a=1\r\nb=2\r\n", "\nleading", "trailing\n", "", "x".repeat(200_000)).forEach { input ->
            val result = runner.run(listOf("cat"), input)
            assertEquals(0, result.exitCode)
            assertEquals(input, result.output, "byte for byte, ${input.length} characters")
        }
    }

    @Test
    fun aCommandThatWritesMoreThanAPipeHoldsIsNotHeldUp() {
        val started = System.nanoTime()
        val result = runner.run(listOf("sh", "-c", "head -c 300000 /dev/zero | tr '\\0' x; head -c 300000 /dev/zero | tr '\\0' y >&2"), null)
        assertEquals(0, result.exitCode)
        assertEquals(300_000, result.output.length)
        assertEquals(300_000, result.error.length)
        assertTrue(System.nanoTime() - started < 4_000_000_000, "read while it runs, not after its deadline")
    }

    @Test
    fun aCommandThatEndsWithoutReadingItsInputIsReportedByItsExitCode() {
        val result = runner.run(listOf("sh", "-c", "echo refused >&2; exit 3"), "x".repeat(1_000_000))
        assertEquals(3, result.exitCode)
        assertEquals("refused", result.error.trim(), "what it said, not a broken pipe")
    }

    @Test
    fun aCommandPastItsDeadlineIsEndedAndSaysSo() {
        val started = System.nanoTime()
        val result = ProcessRunner { 300 }.run(listOf("sleep", "30"), null)
        assertEquals(ProcessRunner.TIMED_OUT, result.exitCode)
        assertEquals("timed out", result.error)
        assertTrue(System.nanoTime() - started < 5_000_000_000, "ended, not waited for")
    }

    @Test
    fun aCommandThatIsNotInstalledThrows() {
        // SecretServiceStore.installed() relies on it.
        assertFailsWith<IOException> { runner.run(listOf("reflux-no-such-command-${System.nanoTime()}"), null) }
    }
}
