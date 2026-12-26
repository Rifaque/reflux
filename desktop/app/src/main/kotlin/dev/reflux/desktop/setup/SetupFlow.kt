package dev.reflux.desktop.setup

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.reflux.core.update.ReleaseVersion
import java.nio.file.Path

/** What Setup would do to the Reflux that is there: the Windows installer's four, by the order of the versions. */
internal enum class SetupMode { NEW, UPDATE, AGAIN, OLDER }

internal fun setupMode(installed: String?, mine: String): SetupMode {
    if (installed == null) return SetupMode.NEW
    val there = ReleaseVersion.parse(installed) ?: return SetupMode.UPDATE
    val here = ReleaseVersion.parse(mine) ?: return SetupMode.UPDATE
    return if (here == there) SetupMode.AGAIN else if (here < there) SetupMode.OLDER else SetupMode.UPDATE
}

/**
 * Setup's course: which page is shown and what each button does. It has no window and starts nothing itself: [work] runs what
 * takes time away from the window, [ui] brings its news back to it.
 */
internal class SetupFlow(
    private val engine: SetupEngine,
    private val places: SetupPlaces,
    private val payload: Path?,
    private val version: String,
    private val computer: SetupComputer,
    private val others: () -> List<SetupOther>,
    private val library: SetupLibrary?,
    private val libraryWorks: () -> Boolean,
    private val packages: SetupPackage?,
    /** Runs a command that begins with the system's own question for a password. */
    private val runAsked: (List<String>) -> Pair<Int, String>?,
    private val removing: Boolean,
    private val desktopHasIcons: Boolean,
    private val work: (() -> Unit) -> Unit,
    private val ui: (() -> Unit) -> Unit,
    private val close: () -> Unit,
    private val openReflux: (Path) -> Unit,
    private val copyText: (String) -> Unit,
    private val space: (Path) -> String,
) {
    private var mode = SetupMode.NEW
    private var task = SetupTask.INSTALL
    private var found: SetupInstalled? = null
    @Volatile private var cancelled = false
    private var after: () -> Unit = {}

    var view by mutableStateOf(
        SetupView(
            version = version, folder = places.usualFolder.toString(), space = space(places.usualFolder), library = homely(places.library),
            manager = packages?.manager, desktopHasIcons = desktopHasIcons && places.desktop != null, page = SetupPage.WORKING, title = "Reflux Setup", words = "Looking at what is here.", buttons = SetupButtons(leave = null),
        ),
    )
        private set

    val actions = SetupActions(
        goOn = { if (view.buttons.main != null) onMain() }, back = { if (view.buttons.other != null) onOther() }, cancel = ::cancel,
        also = { at -> onAlso.getOrNull(at)?.invoke() },
        folder = { view = view.copy(folder = it, problem = null, space = space(Path.of(it.ifBlank { "/" }))) },
        inMenu = { view = view.copy(inMenu = it) }, onDesktop = { view = view.copy(onDesktop = it) },
        everyone = { view = view.copy(everyone = it, problem = null) },
        copyCommand = { view.command?.let(copyText) },
    )

    private var onMain: () -> Unit = {}
    private var onOther: () -> Unit = {}
    private var onAlso: List<() -> Unit> = emptyList()

    /** Escape and Cancel: away, or, while files are copied, back to how it was. */
    private fun cancel() {
        when {
            view.buttons.leave == null -> {}
            view.page == SetupPage.INSTALLING -> cancelled = true
            else -> close()
        }
    }

    fun start() = work {
        val news = runCatching {
            if (computer.asRoot) throw SetupProblem("Reflux Setup installs for one person and must not run as root. Close it and open it as yourself, without sudo.")
            val recovery = engine.alone { engine.recover() }
            recovery to (engine.installed() to others())
        }
        ui {
            news.onFailure { say("Reflux can't be installed", it.message ?: "Something went wrong.") }.onSuccess { (_, there) ->
                found = there.first
                mode = setupMode(there.first?.version, version)
                there.first?.let { view = view.copy(folder = it.folder.toString(), inMenu = it.choices.inMenu, onDesktop = it.choices.onDesktop) }
                val owner = there.second.filterIsInstance<SetupOther.Package>().firstOrNull()
                when {
                    removing || payload != null && payload == there.first?.folder -> askToRemove()
                    payload == null -> say("Reflux can't be installed", "This copy of Reflux has no files to install. Download Reflux Setup again.")
                    owner != null && packages?.manager == owner.manager -> updatePackage(owner, packages)
                    owner != null -> elsewhere(owner)
                    else -> welcome(there.second)
                }
            }
        }
    }

    private fun welcome(others: List<SetupOther>) {
        val old = found?.version
        val flatpak = others.filterIsInstance<SetupOther.Flatpak>().firstOrNull()
        val (title, words) = when (mode) {
            SetupMode.NEW -> "Your media,\nplayed well." to "Films and shows from your folders, network shares, Jellyfin and Plex, in one library. No account needed."
            SetupMode.UPDATE -> "Update Reflux" to "From $old to $version. Your library and settings stay as they are."
            SetupMode.AGAIN -> "Reflux is already\ninstalled" to "This is the version you have. Repair puts back files that are missing or changed; Reinstall replaces them all. Your library and settings stay as they are."
            SetupMode.OLDER -> "This is an\nolder Reflux" to "You have $old; this is $version. An older Reflux may not open a newer one's library. If it can't, it says so and changes nothing in it."
        }
        // What else is there is said once, under what the page is for.
        val beside = when {
            flatpak != null -> "Reflux is here as a Flatpak too, with a library of its own. It is left as it is."
            else -> others.filterIsInstance<SetupOther.Portable>().firstOrNull()?.let { "The menu now starts ${homely(it.program)}. It will start this one; that one stays, and both use one library." }
        }
        val older = mode == SetupMode.OLDER
        show(
            SetupPage.WELCOME, title, words, small = beside,
            buttons = SetupButtons(main = when (mode) { SetupMode.NEW -> "Continue"; SetupMode.UPDATE -> "Update"; SetupMode.AGAIN -> "Repair"; SetupMode.OLDER -> "Install anyway" }, leaveFirst = older),
            also = when (mode) {
                SetupMode.NEW -> emptyList()
                SetupMode.UPDATE -> listOf("Repair" to { begin(SetupTask.REPAIR) }, "Reinstall" to { begin(SetupTask.REINSTALL) }, "Uninstall" to ::askToRemove)
                SetupMode.AGAIN -> listOf("Reinstall" to { begin(SetupTask.REINSTALL) }, "Uninstall" to ::askToRemove)
                SetupMode.OLDER -> listOf("Uninstall" to ::askToRemove)
            },
            onMain = { if (mode == SetupMode.NEW) folderPage(others) else begin(if (mode == SetupMode.AGAIN) SetupTask.REPAIR else SetupTask.UPDATE) },
        )
    }

    private fun begin(what: SetupTask) { task = what; checkLibrary() }

    /** What is being done and what was not, in a page's title. */
    private fun doing() = when { task == SetupTask.REPAIR -> "Repairing Reflux"; task == SetupTask.REINSTALL -> "Reinstalling Reflux"; mode == SetupMode.UPDATE -> "Updating Reflux"; else -> "Installing Reflux" }
    private fun undone() = "Reflux wasn't\n" + when { task == SetupTask.REPAIR -> "repaired"; task == SetupTask.REINSTALL -> "reinstalled"; mode == SetupMode.UPDATE -> "updated"; else -> "installed" }

    private fun folderPage(others: List<SetupOther>) = show(
        SetupPage.FOLDER, "Install Reflux", "", buttons = SetupButtons(main = "Install", other = "Back"),
        onMain = {
            if (view.everyone && packages != null) return@show forEveryone(packages)
            val problem = runCatching { engine.folderProblem(Path.of(view.folder)) }.getOrElse { "That is not a folder's name." }
            if (problem != null) view = view.copy(problem = problem) else checkLibrary()
        },
        onOther = { welcome(others) },
    )

    /** Reflux plays with the system's libmpv. Without it Reflux still installs, and says the same when a film is started. */
    private fun checkLibrary() {
        if (libraryWorks()) return install()
        val need = library
        val can = need?.command?.isNotEmpty() == true
        show(
            SetupPage.SAYS, "Reflux needs\nlibmpv", when {
                need == null -> "It plays your films and is part of mpv. Install your distribution's libmpv package, with this or later."
                can -> "It plays your films and comes from ${computer.name}. Your system asks for your password, then runs this and nothing else:"
                else -> "It plays your films and comes from ${computer.name}. Install it with this command, now or later:"
            },
            command = if (can) need!!.command.drop(1).joinToString(" ") else need?.shown,
            buttons = SetupButtons(main = if (can) "Install libmpv" else "Continue", other = if (can) "Skip" else null),
            onMain = { if (can) installLibrary(need!!) else install() }, onOther = ::install,
        )
    }

    private fun installLibrary(need: SetupLibrary) {
        show(SetupPage.WORKING, "Installing\nlibmpv", "Your system asks for your password, then installs ${need.packageName}. This can take a minute.", buttons = SetupButtons(leave = null))
        work {
            val said = runAsked(need.command)
            val works = libraryWorks()
            ui {
                if (works) install() else show(
                    // 126: the person closed the question. 127: nobody could ask it.
                    SetupPage.SAYS, "libmpv wasn't\ninstalled",
                    (if (said?.first == 126) "The question for your password was closed, so nothing was changed." else "Your package manager did not install it.") +
                        " You can go on without it and run this later:",
                    command = need.shown, buttons = SetupButtons(main = "Continue", other = "Try again"),
                    onMain = ::install, onOther = { installLibrary(need) },
                )
            }
        }
    }

    private fun install() {
        val image = payload ?: return
        val wanted = Path.of(view.folder)
        val choices = SetupChoices(view.inMenu, view.onDesktop && view.desktopHasIcons)
        cancelled = false
        // Another version's files cannot be put back from this one: over an older Reflux, repairing is updating, whole.
        val repairing = task == SetupTask.REPAIR && mode == SetupMode.AGAIN
        show(SetupPage.INSTALLING, doing(), "", buttons = SetupButtons(), step = if (repairing) "Checking every file" else "Copying Reflux")
        work {
            val end = runCatching {
                engine.alone {
                    val progress = { stage: SetupStage, done: Float ->
                        ui {
                            if (view.page == SetupPage.INSTALLING) view = when (stage) {
                                SetupStage.COPYING -> view.copy(done = done * 0.95f, step = if (done < 1f) "Copying Reflux" else "Trying it")
                                // From here it is finished, not stopped: the new one is taking the old one's place.
                                else -> view.copy(done = if (stage == SetupStage.SWAPPING) 0.97f else 0.99f, step = "Finishing", buttons = SetupButtons(leave = null))
                            }
                        }
                    }
                    if (repairing) engine.repair(image, version, { cancelled }, progress) else { engine.install(image, version, wanted, choices, { cancelled }, progress); null }
                }
            }
            ui { end.fold({ wrong -> ready(wanted, wrong) }) { failed(it) } }
        }
    }

    /** The package is made here, and the person's package manager installs it with what it needs, libmpv included. */
    private fun forEveryone(kind: SetupPackage) {
        cancelled = false
        show(SetupPage.INSTALLING, doing(), "", buttons = SetupButtons(), step = "Making the package")
        work {
            val end = runCatching {
                SetupEveryone(kind, engine, payload, version, runAsked).install(
                    again = mode == SetupMode.AGAIN, cancelled = { cancelled },
                    // From here the package manager has it, and it is not cut off.
                    asking = { ui { view = view.copy(done = 0.6f, step = "${kind.manager} is installing it. Your system asks for your password", buttons = SetupButtons(leave = null)) } },
                ) { done -> ui { if (view.page == SetupPage.INSTALLING) view = view.copy(done = done * 0.6f) } }
            }
            ui { end.fold({ ready(Path.of(SetupPackage.FOLDER)) }) { why -> if (why is SetupCancelled) close() else packageFailed(kind, why) } }
        }
    }

    private fun packageFailed(kind: SetupPackage, why: Throwable) = show(
        SetupPage.SAYS, undone(), why.message ?: why.javaClass.simpleName,
        // Back is where installing for one person can be chosen instead; there is no such page where a package is there already.
        buttons = SetupButtons(main = "Try again", other = if (mode == SetupMode.NEW) "Back" else null, leave = "Close"),
        onMain = { forEveryone(kind) }, onOther = { folderPage(emptyList()) },
    )

    /** A Reflux the package manager owns is updated by it, and only when asked. */
    private fun updatePackage(owner: SetupOther.Package, kind: SetupPackage) {
        val there = owner.version
        mode = when {
            there == null -> SetupMode.UPDATE
            there.substringBeforeLast('-') == kind.versionOf(version) || there == kind.versionOf(version) -> SetupMode.AGAIN
            else -> setupMode(kind.upstream(there), version)
        }
        if (mode == SetupMode.OLDER) return show(
            SetupPage.SAYS, "This is an\nolder Reflux", "${owner.manager} installed ${kind.upstream(there!!)} for everyone; this is $version. Setup does not put an older one in its place. To have it, remove the newer one first; your library stays, but an older Reflux may not open it.",
            command = owner.remove, buttons = SetupButtons(leave = "Close"), also = listOf("Uninstall" to { askToRemove(kind) }),
        )
        fun go(what: SetupTask): () -> Unit = { task = what; forEveryone(kind) }
        val more = listOf("Reinstall" to go(SetupTask.REINSTALL), "Uninstall" to { askToRemove(kind) })
        show(
            SetupPage.WELCOME, if (mode == SetupMode.AGAIN) "Reflux is already\ninstalled" else "Update Reflux",
            (if (mode == SetupMode.AGAIN) "${owner.manager} installed this version for everyone. It can put its files back as they were." else "${owner.manager} installed Reflux for everyone here, and it puts $version in its place.") + " Your system asks for your password. Your library stays as it is.",
            buttons = SetupButtons(main = if (mode == SetupMode.AGAIN) "Repair" else "Update"), onMain = go(if (mode == SetupMode.AGAIN) SetupTask.REPAIR else SetupTask.UPDATE),
            also = if (mode == SetupMode.AGAIN) more else listOf("Repair" to go(SetupTask.REPAIR)) + more,
        )
    }

    /** [wrong] is how many files a repair found missing or changed. */
    private fun ready(folder: Path, wrong: Int? = null) = show(
        SetupPage.READY, "Reflux is ready",
        when {
            mode == SetupMode.NEW -> "Point it at a folder or a server, and it does the rest."
            wrong == 0 -> "Every file of version $version is as it should be. Your library and settings are as you left them."
            wrong != null -> "$wrong ${if (wrong == 1) "file was" else "files were"} missing or changed, and ${if (wrong == 1) "is" else "are"} right again. Your library and settings are as you left them."
            else -> "Version $version. Your library and settings are as you left them."
        },
        small = engine.notes.joinToString(" ").ifEmpty { null }, buttons = SetupButtons(main = "Open Reflux", leave = "Close"),
        onMain = { openReflux(folder); close() },
    )

    private fun failed(why: Throwable) {
        if (why is SetupCancelled) return close()
        val problem = why.message ?: why.javaClass.simpleName
        if ("Reflux is open" in problem) return show(
            SetupPage.SAYS, "Reflux is open", "Close it, then go on. Setup never closes it for you, so nothing you are watching is cut off.",
            buttons = SetupButtons(main = "Continue"), onMain = after.takeIf { it !== NOTHING } ?: ::install,
        )
        show(
            SetupPage.SAYS, undone(), problem,
            buttons = SetupButtons(main = "Try again", leave = "Close"), onMain = if (mode == SetupMode.NEW) ({ folderPage(emptyList()) }) else ::install,
        )
    }

    private fun elsewhere(owner: SetupOther.Package) = show(
        SetupPage.SAYS, "Reflux is already\ninstalled",
        "${owner.manager} installed it for everyone on this computer, and Setup never changes another installer's files. To use Setup instead, remove it first; your library stays." +
            if (owner.remove.isEmpty()) "" else " The command is:",
        command = owner.remove.ifEmpty { null }, buttons = SetupButtons(leave = "Close"),
    )

    private fun askToRemove() {
        val there = found ?: return say("Reflux isn't\ninstalled", "Reflux Setup has not installed Reflux here, so there is nothing to uninstall.")
        after = ::remove
        show(
            SetupPage.SAYS, "Uninstall Reflux?", "It is removed from ${homely(there.folder)} and from your menu. Your library, settings and downloads stay in ${homely(places.library)}.",
            buttons = SetupButtons(main = "Uninstall", leaveFirst = true), onMain = ::remove,
        )
    }

    private fun askToRemove(kind: SetupPackage) = show(
        SetupPage.SAYS, "Uninstall Reflux?", "${kind.manager} removes it for everyone on this computer, and your system asks for your password. Your library, settings and downloads stay in ${homely(places.library)}.",
        buttons = SetupButtons(main = "Uninstall", leaveFirst = true), onMain = { remove(kind) },
    )

    private fun remove(kind: SetupPackage) {
        show(SetupPage.WORKING, "Uninstalling\nReflux", "Your system asks for your password.", buttons = SetupButtons(leave = null))
        work {
            val end = runCatching { SetupEveryone(kind, engine, payload, version, runAsked).remove {} }
            ui { end.fold({ removed() }) { notRemoved(it) { remove(kind) } } }
        }
    }

    private fun removed() = show(
        SetupPage.SAYS, "Reflux is\nuninstalled", "Your library, settings and downloads are still in ${homely(places.library)}. Installed again, Reflux opens them.",
        small = engine.notes.joinToString(" ").ifEmpty { null }, buttons = SetupButtons(leave = "Close"),
    )

    private fun notRemoved(why: Throwable, again: () -> Unit) =
        show(SetupPage.SAYS, "Reflux wasn't\nuninstalled", why.message ?: why.javaClass.simpleName, buttons = SetupButtons(main = "Try again", leave = "Close"), onMain = again)

    private fun remove() {
        show(SetupPage.WORKING, "Uninstalling\nReflux", "", buttons = SetupButtons(leave = null))
        work {
            val end = runCatching { engine.alone { engine.uninstall() } }
            ui {
                end.onFailure {
                    if ("Reflux is open" in it.message.orEmpty()) failed(it)
                    else notRemoved(it, ::remove)
                }.onSuccess { removed() }
            }
        }
    }

    private fun say(title: String, words: String) = show(SetupPage.SAYS, title, words, buttons = SetupButtons(leave = "Close"))

    private fun show(
        page: SetupPage, title: String, words: String, small: String? = null, command: String? = null, buttons: SetupButtons, step: String = "",
        onMain: () -> Unit = {}, onOther: () -> Unit = {}, also: List<Pair<String, () -> Unit>> = emptyList(),
    ) {
        this.onMain = onMain
        this.onOther = onOther
        onAlso = also.map { it.second }
        view = view.copy(page = page, title = title, words = words, small = small, command = command, buttons = buttons.copy(also = also.map { it.first }), step = step, done = 0f, problem = null, turn = view.turn + 1)
    }

    private fun homely(path: Path): String = if (path.startsWith(places.home)) "~/" + places.home.relativize(path).joinToString("/") else path.toString()

    init { after = NOTHING }

    private companion object { val NOTHING: () -> Unit = {} }
}
