package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.onAllNodesWithContentDescription
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.detailsModel
import dev.reflux.ui.state.homeModel
import dev.reflux.library.identificationStatus
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assume.assumeTrue
import java.io.File
import kotlin.test.Test

/**
 * The RC 1 performance audit's screen measurements (docs/engineering/PERFORMANCE-AUDIT.md): how long each screen takes
 * from being asked for until its content is there, on B-006's large library (1,000 films, 200 shows of 50 episodes: 11,000
 * files), the first time (cold) and again (warm). Only with `-Preflux.perf=true`; numbers go to the console and to
 * `build/perf/screens.txt`. Rendered offscreen in software, so the numbers compare screens with each other and builds with
 * each other on one machine; they are not a device's frame times.
 */
@OptIn(ExperimentalTestApi::class)
class ScreenEntryPerformanceTest {
    private val words = listOf("Night", "River", "Glass", "Silent", "Echo", "Winter", "Paper", "Iron", "Golden", "Hollow", "Crimson", "Northern", "Last", "Hidden", "Broken", "Velvet")
    private fun name(i: Int) = "${words[i % words.size]} ${words[(i / words.size) % words.size]} ${i / (words.size * words.size) + 1}"

    private fun large(): TestWorld = TestWorld(metadata = false).apply {
        repeat(1_000) { i ->
            val title = name(i)
            val year = 1960 + i % 60
            file("$title ($year)/${title.replace(' ', '.')}.$year.1080p.BluRay.x264.mkv")
        }
        repeat(200) { s ->
            val show = "Show ${name(s + 3_000)}"
            repeat(50) { e ->
                file("$show/Season %02d/${show.replace(' ', '.')}.S%02dE%02d.1080p.WEB-DL.mkv".format(e / 10 + 1, e / 10 + 1, e % 10 + 1))
            }
        }
        runBlocking { pipeline.refresh() }
    }

    private val film = Regex("^(${words.joinToString("|")}) \\w+ \\d+")
    private val show = Regex("^Show (${words.joinToString("|")}) ")

    private fun DesktopComposeUiTest.any(pattern: Regex) = onAllNodes(
        SemanticsMatcher("a library title") { node ->
            node.config.getOrNull(SemanticsProperties.Text)?.any { pattern.containsMatchIn(it.text) } == true ||
                node.config.getOrNull(SemanticsProperties.ContentDescription)?.any { pattern.containsMatchIn(it) } == true
        },
    ).fetchSemanticsNodes().isNotEmpty()

    private fun DesktopComposeUiTest.paneTitled(title: String) = onAllNodes(
        SemanticsMatcher(title) { it.config.getOrNull(SemanticsProperties.PaneTitle) == title },
    ).fetchSemanticsNodes().isNotEmpty()

    /** Milliseconds from [action] until [ready]. */
    private fun DesktopComposeUiTest.timed(what: String, action: () -> Unit, ready: () -> Boolean): Long {
        val began = System.nanoTime()
        runOnUiThread(action)
        await(what) { ready() }
        return (System.nanoTime() - began) / 1_000_000
    }

    private class Case(val name: String, val leave: Destination.Section = Destination.Home, val action: (AppState) -> Unit, val ready: DesktopComposeUiTest.() -> Boolean)

    @Test
    fun everyScreenOnALargeLibrary() {
        assumeTrue("-Preflux.perf=true runs it", System.getProperty("reflux.perf") == "true")
        val builtAt = System.nanoTime()
        val world = large()
        val buildMs = (System.nanoTime() - builtAt) / 1_000_000
        val firstFilm = world.library.movies().first().item.id
        val firstShow = world.library.shows().first().item.id
        val platform = FakePlatform()
        val cases = listOf(
            Case("Home", Destination.Settings, { it.go(Destination.Home) }) { any(film) || any(show) },
            Case("Movies", action = { it.go(Destination.Movies) }) { any(film) && !saysAnywhere("Recently Added") },
            Case("Shows", action = { it.go(Destination.Shows) }) { any(show) && !saysAnywhere("Recently Added") },
            Case("Search (open)", action = { it.go(Destination.Search) }) { !saysAnywhere("Recently Added") && saysAnywhere("Search") },
            Case("Search (results for \"Crimson\")", Destination.Search, { it.searchQuery = "Crimson" }) { any(Regex("^Crimson \\w+ \\d+")) },
            Case("Quick View (film)", action = { it.openQuickView(firstFilm) }) { paneTitled("Quick view") },
            Case("Details (film)", action = { it.navigator.open(Destination.Details(firstFilm)) }) { saysAnywhere("Play") && !saysAnywhere("Recently Added") },
            Case("Details (show, 50 episodes)", action = { it.navigator.open(Destination.Details(firstShow)) }) { onAllNodesWithContentDescription("Episode", substring = true).fetchSemanticsNodes().isNotEmpty() || saysAnywhere("Season 1") },
            Case("Sources", action = { it.go(Destination.Sources) }) { saysAnywhere("Add media") },
            Case("Settings", action = { it.go(Destination.Settings) }) { saysAnywhere("Appearance") },
            Case("Profiles", action = { it.go(Destination.Profiles) }) { saysAnywhere("Add a profile") },
            Case("Player (film)", action = { it.play(firstFilm) }) { platform.players.isNotEmpty() && onAllNodesWithContentDescription("Timeline").fetchSemanticsNodes().isNotEmpty() },
        )
        val lines = mutableListOf("Library: 1,000 films, 200 shows x 50 episodes (11,000 files); scan and read ${buildMs} ms", "screen | cold ms | warm ms (median of 3)")
        screen(world, platform) { app ->
            awaitText("Recently Added")
            for (case in cases) {
                fun reset() {
                    if (app.playback != null) {
                        runOnUiThread { app.scope.launch { app.finishPlayback() } }
                        await("the player to close") { app.playback == null }
                    }
                    platform.players.clear()
                    runOnIdle {
                        app.closeQuickView()
                        app.searchQuery = ""
                        app.go(case.leave)
                    }
                    waitForIdle()
                }
                reset()
                val cold = timed(case.name, { case.action(app) }) { case.ready(this) }
                val warm = List(3) { reset(); timed(case.name, { case.action(app) }) { case.ready(this) } }.sorted()[1]
                lines += "${case.name} | $cold | $warm"
                println("PERF " + lines.last())
            }
        }
        // What the slowest page reads before it can draw, apart from drawing (median of 7, after the screens warmed the library).
        val device = platform.device
        fun model(name: String, block: () -> Unit) {
            val runs = List(7) { val began = System.nanoTime(); block(); (System.nanoTime() - began) / 1_000_000 }.sorted()
            lines += "model: $name | ${runs[3]} ms median (${runs.first()} to ${runs.last()})"
            println("PERF " + lines.last())
        }
        model("details of a 50-episode show") { world.library.detailsModel(firstShow, device) }
        model("its identification status") { world.library.identificationStatus(firstShow) }
        model("details of a film") { world.library.detailsModel(firstFilm, device) }
        model("Home") { world.library.homeModel(dev.reflux.library.RowFits(8, 4)) }
        lines.take(2).forEach { println("PERF $it") }
        File("build/perf").apply { mkdirs() }.resolve("screens.txt").writeText(lines.joinToString("\n") + "\n")
        world.delete()
    }
}
