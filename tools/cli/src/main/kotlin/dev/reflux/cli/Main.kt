package dev.reflux.cli

import dev.reflux.core.model.Availability
import dev.reflux.core.model.Episode
import dev.reflux.core.model.MediaItem
import dev.reflux.core.model.Movie
import dev.reflux.core.model.Show
import dev.reflux.core.playback.PlaybackController
import dev.reflux.core.playback.PlayerStatus
import dev.reflux.core.playback.TrackPreferences
import dev.reflux.core.watch.ResumeBasis
import dev.reflux.desktop.engine.DesktopEnvironment
import dev.reflux.desktop.engine.FolderAddition
import dev.reflux.library.LibraryEntry
import dev.reflux.library.activeProfile
import dev.reflux.library.newsHistory
import dev.reflux.library.notificationPrefs
import dev.reflux.library.SyncingWatchReporter
import dev.reflux.library.VersionInfo
import dev.reflux.library.diagnostics
import dev.reflux.library.planPlayback
import dev.reflux.core.source.ConnectionKind
import dev.reflux.core.source.ConnectionRequest
import dev.reflux.library.ConnectResult
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.nio.file.Files
import java.nio.file.Path
import java.util.Locale
import kotlin.system.exitProcess

private const val USAGE = """Reflux developer CLI - runs the real Reflux engine against your media.

Usage: reflux <command> [arguments]

  add <folder> [name]          Add a local media folder (read-only; files are never modified)
  jellyfin <server> <user>     Sign in to a Jellyfin server (password from REFLUX_JELLYFIN_PASSWORD or prompt)
  webdav <url> [user]          Add a WebDAV share, read-only (password from REFLUX_WEBDAV_PASSWORD or prompt)
  smb <host[:port]/share[/folder]> [user]
                               Add an SMB share, read-only (password from REFLUX_SMB_PASSWORD or prompt)
  sources                      List sources and whether they are reachable
  refresh                      Scan all sources, probe new files, fetch metadata and artwork
  library                      List movies and shows
  search <query...>            Smart search, e.g.  reflux search 4k movies I haven't watched
  info <query...>              Versions of the best match and which one would play here
  play <query...>              Play the best match in an mpv window (use --from-start to ignore resume)
  doctor                       Library health: weak identification, missing episodes, offline sources
  monitor                      One background check: read what changed, record and show new media (what a schedule runs)

Data lives in the platform data directory (override with REFLUX_HOME).
Metadata needs a Trakt Client ID in REFLUX_TRAKT_CLIENT_ID."""

fun main(args: Array<String>) {
    // libmpv needs the numeric locale to be C (B-031; NumericLocale).
    dev.reflux.playback.mpv.NumericLocale.prepareProcess()
    exitProcess(run(args))
}

/**
 * Runs one command and returns the process's exit code: 0 when it did what was asked, 1 when it could not (a usage error, an
 * unknown command, a library from a newer Reflux, something not found). The library is opened only for commands that need it.
 */
internal fun run(args: Array<String>, environment: () -> DesktopEnvironment = { DesktopEnvironment() }): Int {
    val command = args.firstOrNull() ?: run {
        println(USAGE)
        return 0
    }
    when (command) {
        "help", "--help", "-h" -> {
            println(USAGE)
            return 0
        }
        !in COMMANDS -> {
            System.err.println("Unknown command '$command'.\n\n$USAGE")
            return 1
        }
    }
    val rest = args.drop(1)
    val env = try {
        environment()
    } catch (e: dev.reflux.library.NewerLibraryException) {
        // A library this version cannot read is a failure, not success: scripts must be able to tell.
        System.err.println(e.message)
        return 1
    } catch (e: dev.reflux.library.LibraryBackupException) {
        System.err.println(e.message)
        return 1
    }
    val ok = runBlocking {
        when (command) {
            "add" -> add(env, rest)
            "jellyfin" -> jellyfin(env, rest)
            "webdav" -> webdav(env, rest)
            "smb" -> smb(env, rest)
            "sources" -> sources(env)
            "refresh" -> refresh(env)
            "library" -> library(env)
            "search" -> search(env, rest.joinToString(" "))
            "info" -> info(env, rest.joinToString(" "))
            "monitor" -> monitor(env)
            "play" -> play(env, rest.filter { it != "--from-start" }.joinToString(" "), resume = "--from-start" !in rest)
            else -> doctor(env)
        }
    }
    return if (ok) 0 else 1
}

/** The commands that work on the library, as [USAGE] lists them. */
internal val COMMANDS = setOf("add", "jellyfin", "webdav", "smb", "sources", "refresh", "library", "search", "info", "play", "doctor", "monitor")

private suspend fun add(env: DesktopEnvironment, args: List<String>): Boolean {
    val folder = args.firstOrNull()?.let { Path.of(it) } ?: return usage("add <folder> [name]")
    return when (val added = env.addLocalFolder(folder, args.getOrNull(1))) {
        is FolderAddition.Added -> {
            added.replaced.forEach { println("${it.displayName} (${it.config}) is inside this folder and was merged into it.") }
            println("Added ${added.source.descriptor.displayName} (${folder.toAbsolutePath().normalize()}). Scanning...")
            refresh(env, added.source.descriptor.id)
        }
        is FolderAddition.AlreadyCovered -> {
            println("Already in the library as part of ${added.by.displayName} (${added.by.config}). Scanning...")
            refresh(env, added.by.id)
        }
        is FolderAddition.NotAFolder -> fail("Not a folder: ${added.path}")
        is FolderAddition.Unreadable -> fail("Cannot read ${added.path} (check its permissions).")
    }
}

/** Connects through the same connectors and the same secure storage as the application. */
private suspend fun connect(env: DesktopEnvironment, kind: ConnectionKind, request: ConnectionRequest): Boolean =
    when (val result = env.connections.connect(kind, request)) {
        is ConnectResult.Failed -> fail("Could not connect: ${result.problem.name.lowercase().replace('_', ' ')}.")
        is ConnectResult.InAnotherProfile -> fail("That account is already signed in on this device, in profile ${result.profileName}.")
        is ConnectResult.Connected -> {
            println("Connected ${result.name}. Reading it...")
            refresh(env, result.sourceId)
        }
    }

private fun secret(variable: String, prompt: String): String? =
    System.getenv(variable) ?: System.console()?.readPassword(prompt)?.concatToString()

private suspend fun jellyfin(env: DesktopEnvironment, args: List<String>): Boolean {
    if (args.size < 2) return usage("jellyfin <server> <user>")
    val password = secret("REFLUX_JELLYFIN_PASSWORD", "Password for ${args[1]}: ")
        ?: return fail("No password: set REFLUX_JELLYFIN_PASSWORD or run in a terminal.")
    return connect(env, ConnectionKind.SERVER, ConnectionRequest(args[0], args[1], password))
}

private suspend fun webdav(env: DesktopEnvironment, args: List<String>): Boolean {
    val url = args.firstOrNull() ?: return usage("webdav <url> [user]")
    val user = args.getOrNull(1)
    val password = user?.let { secret("REFLUX_WEBDAV_PASSWORD", "Password for $it: ") ?: return fail("No password: set REFLUX_WEBDAV_PASSWORD or run in a terminal.") }
    return connect(env, ConnectionKind.SHARE, ConnectionRequest(url, user, password))
}

private suspend fun smb(env: DesktopEnvironment, args: List<String>): Boolean {
    val location = args.firstOrNull() ?: return usage("smb <host[:port]/share[/folder]> [user]")
    val user = args.getOrNull(1)
    val password = user?.let { secret("REFLUX_SMB_PASSWORD", "Password for $it: ") ?: return fail("No password: set REFLUX_SMB_PASSWORD or run in a terminal.") }
    val address = if (location.startsWith("smb://", ignoreCase = true) || location.startsWith("\\\\")) location else "smb://$location"
    return connect(env, ConnectionKind.SHARE, ConnectionRequest(address, user, password))
}

private fun sources(env: DesktopEnvironment): Boolean {
    val sources = env.library.sources()
    if (sources.isEmpty()) println("No sources yet. Add one with: reflux add <folder>")
    for (source in sources) {
        val state = if (source.signInRequired) "sign in again" else when (source.availability) {
            Availability.AVAILABLE -> "online"
            Availability.UNAVAILABLE -> "offline"
            Availability.UNKNOWN -> "not checked"
        }
        println("${source.displayName}  [${source.type}, $state]  ${source.id}")
    }
    return true
}

private suspend fun refresh(env: DesktopEnvironment, only: dev.reflux.core.model.SourceId? = null): Boolean {
    val reports = env.pipeline.refresh(only)
    for (report in reports) {
        val name = env.library.source(report.sourceId)?.displayName ?: report.sourceId.value
        val skipped = report.skipped.entries.joinToString { "${it.value} ${it.key.name.lowercase()}" }.ifEmpty { "none" }
        println("$name: ${report.status.name.lowercase()} - ${report.added} added, ${report.updated} updated, ${report.removed} removed, ${report.unchanged} unchanged; skipped: $skipped; weak identification: ${report.lowConfidence}")
    }
    if (env.prober == null) println("libmpv not found: stream details come from file names only.")
    if (env.metadata == null) println("No Trakt Client ID (REFLUX_TRAKT_CLIENT_ID): titles come from file and folder names; local artwork only.")
    return true
}

private fun library(env: DesktopEnvironment): Boolean {
    val movies = env.library.movies()
    val shows = env.library.shows()
    println("Movies (${movies.size})")
    movies.forEach { println("  ${line(it)}") }
    println("Shows (${shows.size})")
    shows.forEach { println("  ${line(it)}") }
    return true
}

private fun search(env: DesktopEnvironment, query: String): Boolean {
    if (query.isBlank()) return usage("search <query>")
    val result = env.library.smartSearch(query)
    val q = result.query
    if (q.structured) {
        val parts = listOfNotNull(
            q.kinds.takeIf { it.isNotEmpty() }?.joinToString("/") { it.name.lowercase() + "s" },
            q.watched?.let { if (it) "watched" else "unwatched" },
            "in progress".takeIf { q.inProgress },
            "favorites".takeIf { q.favorite },
            q.minHeight?.let { "${it}p+" },
            q.dynamicRange?.name?.replace('_', ' ')?.lowercase(),
            "HDR".takeIf { q.hdr },
            q.genres.takeIf { it.isNotEmpty() }?.joinToString(),
            q.people.takeIf { it.isNotEmpty() }?.joinToString(),
            q.years?.let { "${it.first}-${it.last}" },
            q.maxRuntimeMinutes?.let { "<= $it min" },
            q.minRuntimeMinutes?.let { ">= $it min" },
            q.text.takeIf { it.isNotBlank() }?.let { "\"$it\"" },
        )
        println("Understood: ${parts.joinToString(" | ")}")
    }
    if (result.results.isEmpty()) println("Nothing found.")
    result.results.forEach { println("  ${line(it)}") }
    return true
}

private fun info(env: DesktopEnvironment, query: String): Boolean {
    val entry = bestMatch(env, query) ?: return fail("Nothing matches \"$query\".")
    println(line(entry))
    entry.metadata?.overview?.let { println("  $it") }
    val playable = playableOf(env, entry.item) ?: return fail("Nothing to play.")
    val selection = env.library.selectVersion(playable.id, env.deviceCapabilities())
    selection.ranked.forEachIndexed { index, ranked ->
        val marker = if (index == 0 && ranked.playable) ">" else " "
        val issues = ranked.assessment.issues.joinToString { it.name.lowercase().replace('_', ' ') }.ifEmpty { "plays optimally" }
        val info = env.library.versions(playable.id).first { it.version.id == ranked.version.id }
        println("  $marker ${describe(info)} - $issues")
    }
    selection.decidedBy?.let { println("  chosen by: ${it.name.lowercase().replace('_', ' ')}") }
    return true
}

private suspend fun play(env: DesktopEnvironment, query: String, resume: Boolean): Boolean {
    val entry = bestMatch(env, query) ?: return fail("Nothing matches \"$query\".")
    val playable = playableOf(env, entry.item) ?: return fail("Nothing to play.")
    val device = env.deviceCapabilities()
    val plan = env.library.planPlayback(playable.id, device, env.registry::resolve, resume = resume)
        ?: return fail("No playable version right now (is the source offline?).")
    val player = env.createPlayer(
        // A standalone mpv window with mpv's own controls, since the CLI has no UI of its own.
        mapOf("input-default-bindings" to "yes", "input-vo-keyboard" to "yes", "osc" to "yes", "force-window" to "yes"),
    ) ?: return fail("libmpv is not installed.")
    println("Playing ${plan.request.title}" + (plan.request.startPositionMs?.let { " from ${it / 60_000} min" } ?: ""))
    if (plan.resume.basis == ResumeBasis.ADJUSTED || plan.resume.basis == ResumeBasis.NOT_TRANSFERABLE) {
        println("  a different cut from the one in progress (${plan.resume.basis.name.lowercase().replace('_', ' ')})")
    }
    player.use {
        kotlinx.coroutines.coroutineScope {
            val reporter = SyncingWatchReporter(env.library, plan.version.version, plan.source, this)
            val languages = listOf(Locale.getDefault().language).filter { it.isNotBlank() }.ifEmpty { listOf("en") }
            val controller = PlaybackController(player, playable.id, reporter, TrackPreferences(languages))
            controller.start(this, plan.request)
            player.state.first { it.status == PlayerStatus.PLAYING || it.status == PlayerStatus.ERROR }
            val end = player.state.first { it.status == PlayerStatus.ENDED || it.status == PlayerStatus.ERROR || it.status == PlayerStatus.IDLE }
            end.error?.let { println("Playback error: $it") }
            controller.stop()
        }
    }
    return true
}

/** One monitor pass (BG-01), as a schedule would run it: tells through this system's notifications, and prints what the history now holds. */
private fun monitor(env: DesktopEnvironment): Boolean {
    dev.reflux.desktop.engine.monitor.BackgroundCheck.run(env)
    val profile = env.library.activeProfile()
    println("Notifications for this profile: ${if (env.library.notificationPrefs(profile).enabled) "on" else "off (turn them on in Reflux's Settings)"}")
    env.library.newsHistory(profile, 10).forEach { println("  ${dev.reflux.library.NewsText.of(it).let { text -> "${text.title}: ${text.line}" }} [${it.delivery.name.lowercase()}]") }
    return true
}

private fun doctor(env: DesktopEnvironment): Boolean {
    val report = env.library.diagnostics()
    println("Weak identification (${report.lowConfidence.size}) - fix with Identify:")
    report.lowConfidence.forEach { println("  ${it.version.location.path}") }
    println("No metadata match (${report.unmatched.size}):")
    report.unmatched.forEach { println("  ${line(it)}") }
    println("Several versions (${report.multipleVersions.size}):")
    report.multipleVersions.forEach { println("  ${line(it)}") }
    println("Missing episodes (${report.missingEpisodes.size}):")
    report.missingEpisodes.forEach { println("  ${it.showTitle} ${it.season.title}: ${it.missing.joinToString()}") }
    println("Missing posters (${report.missingArtwork.size})")
    println("Offline sources (${report.unavailableSources.size}):")
    report.unavailableSources.forEach { println("  ${it.displayName}") }
    return true
}

private fun bestMatch(env: DesktopEnvironment, query: String): LibraryEntry? =
    if (query.isBlank()) null else env.library.smartSearch(query).results.firstOrNull()

/** Movies and episodes play themselves; a show plays its Next Up episode, or its first one. */
private fun playableOf(env: DesktopEnvironment, item: MediaItem): MediaItem? = when (item) {
    is Movie, is Episode -> item
    is Show -> env.library.showDetail(item.id)?.let { detail ->
        detail.nextUp ?: detail.seasons.firstOrNull { it.season.number > 0 }?.episodes?.firstOrNull()?.item
    }
    else -> null
}

private fun line(entry: LibraryEntry): String {
    val item = entry.item
    val title = when (item) {
        is Movie -> item.title + (item.year?.let { " ($it)" } ?: "")
        is Show -> item.title + (item.year?.let { " ($it)" } ?: "")
        else -> item.title
    }
    val flags = listOfNotNull(
        "offline".takeIf { entry.availability == Availability.UNAVAILABLE },
        "watched".takeIf { entry.watchState?.completed == true },
        entry.watchState?.takeIf { it.inProgress }?.let { "at ${it.positionMs / 60_000} min" },
        "favorite".takeIf { entry.favorite },
    )
    return title + if (flags.isEmpty()) "" else "  [${flags.joinToString()}]"
}

private fun describe(info: VersionInfo): String {
    val stream = info.version.stream
    val video = stream.video
    val parts = listOfNotNull(
        video?.nominalHeight?.let { "${it}p" },
        video?.codec?.name?.takeIf { it != "UNKNOWN" },
        video?.dynamicRange?.takeIf { it.name != "SDR" }?.name?.replace('_', ' '),
        stream.audio.firstOrNull()?.let { audio -> audio.codec.name + (audio.channels?.let { " ${it}ch" } ?: "") },
        info.version.edition,
        info.locality.name.lowercase().replace('_', ' '),
    )
    return "${info.version.location.path} (${parts.joinToString(", ")})"
}

private fun usage(syntax: String): Boolean = fail("Usage: reflux $syntax")

private fun fail(message: String): Boolean {
    System.err.println(message)
    return false
}
