package dev.reflux.desktop.setup

import java.nio.file.Path

/**
 * Reflux for everyone on the computer, for Setup's window and its command line alike: the package is made here ([kind]), and the system's
 * package manager installs, renews or removes it. [run] runs a command that begins with the question for a password, and gives its exit code
 * and what it said; null where nobody could ask. In every case but a clean end nothing has changed, and why is said in a sentence.
 */
internal class SetupEveryone(
    private val kind: SetupPackage, private val engine: SetupEngine, private val payload: Path?, private val version: String,
    private val run: (List<String>) -> Pair<Int, String>?,
) {
    /** [again] puts the files of the same version back. [asking] is told the command just before the question. */
    fun install(again: Boolean, asking: (List<String>) -> Unit, cancelled: () -> Boolean = { false }, progress: (Float) -> Unit = {}) {
        closed()
        val image = payload ?: throw SetupProblem("This copy of Reflux has no files to install.")
        val file = kind.make(image, version, cancelled = cancelled, progress = progress)
        try {
            if (cancelled()) throw SetupCancelled()
            closed()
            ask(kind.command(file, again), asking, "did not install it")
        } finally {
            file.parent.toFile().deleteRecursively()
        }
    }

    fun remove(asking: (List<String>) -> Unit) {
        closed()
        ask(kind.removal(), asking, "did not remove it")
        engine.forgetSchedule()
    }

    private fun closed() {
        if (engine.opened(Path.of(SetupPackage.FOLDER))) throw SetupProblem("Reflux is open. Close it, then try again. Nothing was changed.")
    }

    private fun ask(command: List<String>, asking: (List<String>) -> Unit, failed: String) {
        asking(command)
        val said = run(command)
        when (said?.first) {
            0 -> Unit
            REFUSED -> throw SetupProblem("The question for your password was closed, so nothing was changed.")
            NOBODY, null -> throw SetupProblem("Your system could not ask for your password, so nothing was changed. Without a password, Reflux can be installed for you only.")
            else -> throw SetupProblem("${kind.manager} $failed" + (said.second.lines().lastOrNull { it.isNotBlank() }?.trim()?.take(300)?.let { ": $it" } ?: "."))
        }
    }

    private companion object {
        /** pkexec's own answers: the person closed the question; it could not be asked. */
        const val REFUSED = 126
        const val NOBODY = 127
    }
}
