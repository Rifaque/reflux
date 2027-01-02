package dev.reflux.desktop.setup

import java.nio.file.Files
import java.nio.file.Path

/** What Setup can be asked to do, in its window and in a terminal. */
internal enum class SetupTask(val argument: String) {
    /** A new one, or an update, or the same again: what is there decides. */
    INSTALL("--install"), UPDATE("--update"), REPAIR("--repair"), REINSTALL("--reinstall"), UNINSTALL("--uninstall")
}

/**
 * Setup without a window, with the engine the window has. With `--terminal`, and nothing said of what to do, it asks. 0 is done, 1 was not done
 * and nothing has changed, 2 was not understood.
 */
internal class SetupCommand(
    private val engine: SetupEngine, private val places: SetupPlaces, private val payload: Path?, private val version: String, private val computer: SetupComputer,
    private val terminal: SetupTerminal = SetupTerminal(),
    private val others: () -> List<SetupOther> = { SetupOther.find(places, engine.installed()?.folder) },
    private val libraryWorks: () -> Boolean = SetupLibrary::works,
    private val packages: () -> SetupPackage? = { SetupPackage.of(computer, ASKERS) },
    private val patienceMs: Long = 60_000,
    private val open: (Path) -> Unit = SetupPrograms::open,
) {
    private val say = terminal.say
    private var asked = emptyList<String>()

    private fun has(argument: String) = argument in asked
    private fun value(argument: String) = asked.firstOrNull { it.startsWith("$argument=") }?.substringAfter('=')

    fun run(arguments: List<String>): Int {
        asked = arguments
        val tasks = SetupTask.entries.filter { has(it.argument) }
        val strange = asked.filter { it !in KNOWN && VALUES.none { name -> it.startsWith("$name=") } }
        strange.forEach { say("Not understood: $it") }
        if (tasks.size > 1) say("Only one at a time: ${tasks.joinToString(", ") { it.argument }}")
        if (strange.isNotEmpty() || tasks.size > 1) { say(HELP); return 2 }
        if (has("--help")) { say(HELP); return 0 }
        return try {
            if (computer.asRoot) throw SetupProblem("Reflux Setup installs for one person and must not run as root. Run it as yourself, without sudo.")
            val made = value("--make-package")
            when {
                has("--after-close") -> { afterClose(tasks.singleOrNull()); return 0 }
                has("--status") -> status()
                made != null -> say(make(Path.of(made)).toString())
                tasks.isEmpty() && !has("--terminal") -> { say(HELP); return 2 }
                else -> perform(tasks.singleOrNull())
            }
            0
        } catch (e: SetupProblem) {
            say(e.message!!)
            1
        }
    }

    /**
     * Asked by a Reflux that is closing for its update: waits for it, does it, says in the file `--report=` names what came of it, and opens
     * the Reflux that is then there. A failure opens the one that was there, which tells of it.
     */
    private fun afterClose(task: SetupTask?) {
        val said = value("--report")?.let(Path::of)
        val there = engine.installed()
        val problem = try {
            there ?: throw SetupProblem("Reflux Setup has not installed Reflux here.")
            val until = System.nanoTime() + patienceMs * 1_000_000
            while (engine.opened(there.folder) && System.nanoTime() < until) Thread.sleep(200)
            perform(task)
            null
        } catch (e: SetupProblem) {
            e.message
        }
        said?.let { runCatching { Files.writeString(it, if (problem == null) "done=${there?.folder}\n" else "problem=$problem\n") } }
        problem?.let(say)
        there?.let { open(it.folder) }
    }

    private fun owner() = others().filterIsInstance<SetupOther.Package>().firstOrNull()

    private fun perform(wanted: SetupTask?) {
        val mine = engine.alone {
            if (engine.recover() != SetupRecovery.NOTHING) say("An earlier Setup did not end; it was put right.")
            engine.installed()
        }
        val owner = owner()
        if (mine == null && owner == null) return absent(wanted)
        // Installed for one person and by a package as well: the person's own is meant, unless --everyone says otherwise.
        val everyone = owner != null && (mine == null || has("--everyone"))
        val there = if (everyone) owner?.version?.let { version -> packages()?.upstream(version) } else mine?.version
        val task = wanted ?: choose(there, if (everyone) "${owner!!.manager}, for everyone" else mine!!.folder.toString())
        if (task == null) return say("Nothing was changed.")
        if (everyone) theirs(owner!!, task, there, chosen = wanted == null) else yours(mine!!, task, chosen = wanted == null)
    }

    private fun absent(wanted: SetupTask?) {
        if (wanted == SetupTask.UPDATE || wanted == SetupTask.REPAIR || wanted == SetupTask.REINSTALL) throw SetupProblem("Reflux is not installed here. Install it with --install.")
        if (wanted == SetupTask.UNINSTALL) throw SetupProblem("Reflux Setup has not installed Reflux here.")
        val kind = packages()
        var everyone = has("--everyone")
        val ask = terminal.ask
        if (wanted == null && ask != null && !everyone) {
            say("Reflux $version is not installed here yet.")
            say("  1) Install it for you only, in ${folder()}; no password")
            if (kind != null) say("  2) Install it for everyone on this computer, through ${kind.manager}, with your password")
            say("  q) Leave")
            when (answer(ask, listOfNotNull("1", "2".takeIf { kind != null }))) { "1" -> Unit; "2" -> everyone = true; else -> return say("Nothing was changed.") }
        }
        if (everyone) return forEveryone(again = false)
        engine.alone { install(engine.installed()) }
        withLibrary()
    }

    /** The four, for a Reflux that is there. Enter updates, which over the same version changes nothing. */
    private fun choose(there: String?, where: String): SetupTask? {
        val ask = terminal.ask ?: throw SetupProblem("Reflux ${there.orEmpty()} is installed ($where). Say what to do with it: --update, --repair, --reinstall or --uninstall --yes. Nothing was changed.")
        say("Reflux ${there.orEmpty()} is installed ($where). This is Reflux Setup $version.")
        val mode = setupMode(there, version)
        say("  1) Update" + when (mode) { SetupMode.AGAIN -> ": you have this version already"; SetupMode.OLDER -> ": you have a newer one already"; else -> " to $version" })
        say("  2) Repair: put back files that are missing or changed")
        say("  3) Reinstall: replace every file of Reflux")
        say("  4) Uninstall")
        say("  q) Leave")
        say("Your library, settings and downloads stay, whichever you choose.")
        return when (answer(ask, listOf("1", "2", "3", "4"))) { "1" -> SetupTask.UPDATE; "2" -> SetupTask.REPAIR; "3" -> SetupTask.REINSTALL; "4" -> SetupTask.UNINSTALL; else -> null }
    }

    /** One of [offered]; the first for Enter; null to leave, which the end of the input is too. */
    private fun answer(ask: (String) -> String?, offered: List<String>): String? {
        repeat(TRIES) {
            val said = ask("Choose [${offered.first()}]: ")?.lowercase() ?: return null
            if (said.isEmpty()) return offered.first()
            if (said in offered) return said
            if (said in setOf("q", "quit", "n", "no")) return null
            say("Answer with one of ${offered.joinToString(", ")}, or q.")
        }
        return null
    }

    private fun yours(there: SetupInstalled, task: SetupTask, chosen: Boolean) {
        val mode = setupMode(there.version, version)
        if (task == SetupTask.INSTALL) owner()?.let { throw notOurs(it) }
        when (task) {
            SetupTask.UNINSTALL -> {
                if (!sure(chosen, "Uninstall Reflux from ${there.folder}?")) return say("Nothing was changed.")
                engine.alone { engine.uninstall() }
                tell()
                say(GONE.format(places.library))
            }
            SetupTask.UPDATE -> when (mode) {
                SetupMode.AGAIN -> say("Reflux $version is installed already. There is nothing to update.")
                SetupMode.OLDER -> say("Reflux ${there.version} is installed, which is newer than $version. There is nothing to update.")
                else -> engine.alone { install(there) }
            }
            SetupTask.REPAIR -> if (mode == SetupMode.AGAIN) repair() else { newerOnly(mode, there.version); engine.alone { install(there) } }
            SetupTask.REINSTALL, SetupTask.INSTALL -> { newerOnly(mode, there.version); engine.alone { install(there) } }
        }
        if (task != SetupTask.UNINSTALL) withLibrary()
    }

    private fun newerOnly(mode: SetupMode, there: String) {
        if (mode == SetupMode.OLDER && !has("--allow-older")) {
            throw SetupProblem("Reflux $there is installed, and this is an older one ($version), which may not open the newer one's library. Nothing was changed. To install it anyway, add --allow-older.")
        }
    }

    private fun repair() {
        val image = payload ?: throw SetupProblem("This copy of Reflux has no files to install.")
        say("Checking every file of Reflux $version")
        val wrong = engine.alone { engine.repair(image, version, progress = ::show) }
        tell()
        say(if (wrong == 0) "Every file is as it should be. The menu entry was written again." else "Reflux is repaired: $wrong ${if (wrong == 1) "file was" else "files were"} missing or changed.")
    }

    private fun install(there: SetupInstalled?) {
        val image = payload ?: throw SetupProblem("This copy of Reflux has no files to install.")
        owner()?.takeIf { there == null }?.let { throw notOurs(it) }
        val choices = there?.choices ?: SetupChoices()
        val done = engine.install(
            image, version, there?.folder?.takeIf { value("--folder") == null } ?: folder(),
            SetupChoices(inMenu = choices.inMenu && !has("--no-menu"), onDesktop = choices.onDesktop || has("--desktop-shortcut")), progress = ::show,
        )
        tell()
        say("Reflux $version is installed in ${done.folder}." + if (there == null) " Start it from your applications menu, or with ${done.folder}/bin/Reflux" else " Your library and settings are as they were.")
    }

    private fun folder() = value("--folder")?.let(Path::of) ?: places.usualFolder
    private fun show(stage: SetupStage, done: Float) { if (stage == SetupStage.COPYING) terminal.progress("Copying Reflux", done) }
    private fun tell() { engine.notes.forEach(say); engine.notes.clear() }

    private fun notOurs(it: SetupOther.Package) =
        SetupProblem("${it.manager} installed Reflux for everyone on this computer, and Setup does not change another installer's files. Use --update, --repair, --reinstall or --uninstall, which ask ${it.manager}, or remove it first; your library stays: ${it.remove}")

    /** Reflux plays with the system's libmpv, which only the system's package manager installs. */
    private fun withLibrary() {
        if (libraryWorks()) return
        val need = SetupLibrary.of(computer, ASKERS) ?: return say("Films need libmpv from your system. Install your distribution's libmpv package, part of mpv.")
        val ask = terminal.ask
        val wanted = need.command.isNotEmpty() && (has("--with-libmpv") || ask != null && !has("--yes") && ask("Films need ${need.packageName} from ${computer.name}. Install it now, with your password? [Y/n]: ")?.lowercase() in setOf("", "y", "yes"))
        if (wanted && terminal.run(need.command)?.first == 0 && libraryWorks()) return say("${need.packageName} is installed.")
        say((if (wanted) "${need.packageName} was not installed." else "Films need libmpv from your system.") + " Install it with: ${need.shown}")
    }

    /** Nothing is taken away on one careless key: asked for by name it needs `--yes`, or a yes in the terminal. */
    private fun sure(chosen: Boolean, question: String): Boolean {
        if (has("--yes") && !chosen) return true
        val ask = terminal.ask ?: throw SetupProblem("Add --yes to uninstall without being asked.")
        say("Your library, settings and downloads stay in ${places.library}.")
        return ask("$question Type yes: ")?.lowercase() == "yes"
    }

    /** The package alone, for whoever installs it in another way. */
    private fun make(folder: Path): Path {
        val kind = SetupPackage.of(computer) { true } ?: throw SetupProblem("Setup makes no package for ${computer.name}. Reflux can be installed for you only.")
        val file = kind.make(payload ?: throw SetupProblem("This copy of Reflux has no files to install."), version, folder)
        return Files.move(file, folder.resolve(file.fileName)).also { file.parent.toFile().deleteRecursively() }
    }

    private fun theirs(owner: SetupOther.Package, task: SetupTask, there: String?, chosen: Boolean) {
        // Said without --everyone it is for one person, and there two would share one menu entry.
        if (task == SetupTask.INSTALL && !has("--everyone")) throw notOurs(owner)
        val kind = packages()?.takeIf { it.manager == owner.manager }
            ?: throw SetupProblem("${owner.manager} installed Reflux, and Setup can't ask it here. " + if (owner.remove.isEmpty()) "" else "It is removed with: ${owner.remove}")
        if (task == SetupTask.UNINSTALL) {
            if (!sure(chosen, "Uninstall Reflux for everyone on this computer?")) return say("Nothing was changed.")
            SetupEveryone(kind, engine, payload, version, terminal.run).remove(::asking)
            return say(GONE.format(places.library))
        }
        val mode = setupMode(there, version)
        if (task == SetupTask.UPDATE && mode == SetupMode.AGAIN) return say("Reflux $version is installed already. There is nothing to update.")
        if (task == SetupTask.UPDATE && mode == SetupMode.OLDER) return say("Reflux $there is installed, which is newer than $version. There is nothing to update.")
        if (mode == SetupMode.OLDER) throw SetupProblem("Reflux $there is installed, and this is an older one ($version). Nothing was changed. Remove the newer one first: ${owner.remove}")
        forEveryone(again = mode == SetupMode.AGAIN)
    }

    private fun forEveryone(again: Boolean) {
        if (engine.installed() != null) throw SetupProblem("Reflux is installed for you only already. Uninstall that one first; your library stays.")
        val kind = packages() ?: throw SetupProblem("Reflux can't be installed for everyone on ${computer.name} by Setup. Without --everyone it is installed for you only.")
        SetupEveryone(kind, engine, payload, version, terminal.run).install(again, ::asking) { terminal.progress("Making the package", it) }
        say("Reflux $version is installed for everyone, in ${SetupPackage.FOLDER}.")
    }

    private fun asking(command: List<String>) = say("Your system asks for your password, then runs: ${command.drop(1).joinToString(" ")}")

    private fun status() {
        engine.installed()?.let { say("Installed by Reflux Setup: ${it.version} in ${it.folder}") } ?: say("Reflux Setup has not installed Reflux here.")
        others().forEach {
            say(when (it) {
                is SetupOther.Package -> "Installed by ${it.manager}. Removed with: ${it.remove}"
                is SetupOther.Flatpak -> "Installed as a Flatpak. Removed with: ${it.remove}"
                is SetupOther.Portable -> "The menu starts ${it.program}"
            })
        }
        say("Installs into: ${engine.installed()?.folder ?: places.usualFolder}")
        say("libmpv: " + if (libraryWorks()) "found" else "not found")
        say("System: ${computer.name}")
    }

    private companion object {
        const val TRIES = 5
        const val GONE = "Reflux is uninstalled. Your library, settings and downloads are still in %s."
        val ASKERS = listOf(SetupPackage.PKEXEC, SetupPackage.SUDO)
        val VALUES = listOf("--folder", "--make-package", "--report")
        val KNOWN = SetupTask.entries.map { it.argument } +
            listOf("--terminal", "--status", "--yes", "--no-menu", "--desktop-shortcut", "--allow-older", "--everyone", "--with-libmpv", "--help", "--after-close")
        val HELP = """
            Reflux Setup. Without anything after it, a window opens.
              --terminal             the same in this terminal: it says what is here and asks what to do
              --install              install or update Reflux for you, without a password
              --update               only if this is newer than what is installed
              --repair               put back files that are missing or changed
              --reinstall            replace every file of Reflux
              --uninstall [--yes]    remove it; your library, settings and downloads stay
              --status               what is installed here
            With them:
              --everyone             for everyone on this computer, through APT, DNF or Pacman, with a password
              --folder=<folder>      where to install; ~/.local/opt/reflux unless you say
              --no-menu              no entry in the applications menu
              --desktop-shortcut     a shortcut on the desktop
              --with-libmpv          install libmpv too where it is missing, with a password
              --allow-older          also over a newer Reflux
              --make-package=<folder> only make the package for everyone, there
        """.trimIndent()
    }
}
