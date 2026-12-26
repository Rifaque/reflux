package dev.reflux.desktop.setup

import java.nio.file.Files
import java.nio.file.Path

/** The terminal Setup was started from, or none: a script, a scheduler, a pipe. */
internal class SetupTerminal(
    val say: (String) -> Unit = ::println,
    /** Shows a question and gives the answer; null when the input ended. Itself null where nobody can answer. */
    val ask: ((String) -> String?)? = null,
    /** Runs a command that begins with the question for a password. */
    val run: (List<String>) -> Pair<Int, String>? = { SetupPrograms.run(*it.toTypedArray(), seconds = LONG) },
    /** Shows how much is done, from 0 to 1, on one line of its own. */
    val progress: (String, Float) -> Unit = { _, _ -> },
) {
    companion object {
        private const val LONG = 1800L

        fun here(): SetupTerminal {
            val console = System.console() ?: return SetupTerminal(run = ::unasked)
            var shown = -1
            return SetupTerminal(
                ask = { question -> console.printf("%s", question); console.flush(); console.readLine()?.trim() }, run = ::asked,
                progress = { what, done ->
                    val now = (done * 100).toInt()
                    if (now != shown) {
                        shown = now
                        print("\r$what  $now %   " + if (now >= 100) "\n" else "")
                        System.out.flush()
                    }
                },
            )
        }

        private fun sudo() = Files.isExecutable(Path.of(SetupPackage.SUDO))

        /** In a terminal sudo asks, and what the package manager says is seen as it says it. */
        private fun asked(command: List<String>): Pair<Int, String>? {
            if (!sudo()) return SetupPrograms.run(*command.toTypedArray(), seconds = LONG)
            return runCatching { SetupPrograms.builder(SetupPackage.SUDO, *command.drop(1).toTypedArray()).inheritIO().start().waitFor() to "" }.getOrNull()
        }

        /** With nobody at a terminal: sudo where it needs no password, or else the desktop's own question. */
        private fun unasked(command: List<String>): Pair<Int, String>? {
            val free = sudo() && SetupPrograms.run(SetupPackage.SUDO, "-n", "true")?.first == 0
            val whole = if (free) listOf(SetupPackage.SUDO, "-n") + command.drop(1) else command
            return SetupPrograms.run(*whole.toTypedArray(), seconds = LONG)
        }
    }
}
