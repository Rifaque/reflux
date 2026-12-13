package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import dev.reflux.sources.local.LocalFolderSource
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * UX-15, AC-UX-15-1: the longest things a library can hold (a title of one unbroken word, a path of long folders, a source
 * and a profile with long names, a season of sixty episodes) on a phone, a tablet, a desk and a television. On every page:
 * no words over one another, no word cut by what holds it, nothing carried past the window that is not in a row meant to
 * scroll, and nothing that is already there moves when artwork arrives.
 */
@OptIn(ExperimentalTestApi::class)
class WorstCaseTextTest {
    private val oneWord = "Supercalifragilisticexpialidocious".repeat(3)
    private val folder = "Quarterly-Archive-Of-Home-Recordings-".repeat(2)
    private val sourceName = "The family's network storage in the basement, second shelf, behind the router"
    private val profileName = "Wolfeschlegelsteinhausenbergerdorff"

    private fun world(): TestWorld = TestWorld(metadata = false).also { world ->
        world.file("$oneWord (2010).mkv")
        world.file("$folder/Annual Family Reunion Recordings 2011 and Later/$folder (2012).mkv")
        world.file("Heat (1995)/Heat.1995.1080p.BluRay.x264.mkv")
        for (episode in 1..60) world.file("A Show With A Name That Goes On/Season 1/A.Show.With.A.Name.That.Goes.On.S01E${"%02d".format(episode)}.$oneWord.mkv")
        val other = world.mediaRoot().resolveSibling("Other").apply { mkdirs() }
        java.io.File(other, "Other (2001).mkv").writeBytes(ByteArray(8))
        val source = LocalFolderSource(other.toPath(), sourceName)
        world.library.addSource(source, other.toString())
        world.registry.register(source)
        runBlocking { world.pipeline.refresh() }
    }


    private data class Size(val name: String, val width: Int, val height: Int, val density: Float = 1f, val television: Boolean = false)

    private val sizes = listOf(Size("phone", 360, 780), Size("tablet", 800, 1000), Size("desk", 1440, 900), Size("television", TV_WIDTH, TV_HEIGHT, TV_DENSITY, true))

    private fun DesktopComposeUiTest.texts(): List<SemanticsNode> =
        onAllNodes(SemanticsMatcher("text") { SemanticsActions.GetTextLayoutResult in it.config }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { !it.boundsInRoot.isEmpty && !it.layoutInfo.isPlaced.not() }

    private fun SemanticsNode.words(): String = config.getOrNull(SemanticsProperties.Text)?.joinToString(" ") { it.text } ?: ""

    private fun SemanticsNode.scrollsSideways(): Boolean = generateSequence(parent) { it.parent }.any { SemanticsProperties.HorizontalScrollAxisRange in it.config }

    private fun DesktopComposeUiTest.findings(page: String, size: Size): List<String> {
        waitForIdle()
        val window = Rect(0f, 0f, size.width * size.density, size.height * size.density)
        val nodes = texts().filter { it.words().isNotBlank() }
        val found = mutableListOf<String>()
        for (node in nodes) {
            val b = node.boundsInRoot
            // Carried past the window by something that is not a row meant to scroll.
            if (!node.scrollsSideways() && (b.left < -1f || b.right > window.right + 1f)) found += "$page ${size.name}: \"${node.words().take(40)}\" past the window's side: $b"
            // Cut by what holds it: laid out whole inside the window, drawn smaller.
            val laid = Rect(node.positionInRoot, androidx.compose.ui.geometry.Size(node.size.width.toFloat(), node.size.height.toFloat()))
            if (window.contains(laid.topLeft) && window.contains(laid.bottomRight.copy(x = laid.right - 1f, y = laid.bottom - 1f)) && (b.width < laid.width - 1.5f || b.height < laid.height - 1.5f)) {
                found += "$page ${size.name}: \"${node.words().take(40)}\" cut by its container: drawn $b of $laid"
            }
        }
        // Words over one another.
        for (i in nodes.indices) for (j in i + 1 until nodes.size) {
            val a = nodes[i].boundsInRoot; val b = nodes[j].boundsInRoot
            val over = a.intersect(b)
            if (over.width > 2f && over.height > 3f && window.overlaps(over)) {
                found += "$page ${size.name}: \"${nodes[i].words().take(30)}\" over \"${nodes[j].words().take(30)}\": $a $b"
            }
        }
        return found
    }

    /** Where every word is, by its words and its place in reading order, once a page has settled. */
    private fun DesktopComposeUiTest.placed(): Map<String, Rect> {
        waitForIdle()
        val seen = mutableMapOf<String, Int>()
        return texts().filter { it.words().isNotBlank() }.sortedWith(compareBy({ it.positionInRoot.y }, { it.positionInRoot.x })).associate {
            val n = seen.merge(it.words(), 1, Int::plus)!!
            "${it.words()}#$n" to it.boundsInRoot
        }
    }

    private fun pages(app: AppState): List<Pair<String, () -> Unit>> = listOf(
        "home" to { app.go(Destination.Home) },
        "movies" to { app.go(Destination.Movies) },
        "shows" to { app.go(Destination.Shows) },
        "details" to { app.navigator.open(Destination.Details(app.library.movies().first { it.item.title.startsWith("Supercali") }.item.id)) },
        "show" to { app.navigator.open(Destination.Details(app.library.shows().single().item.id)) },
        "sources" to { app.go(Destination.Sources) },
        "profiles" to { app.go(Destination.Profiles) },
        "settings" to { app.go(Destination.Settings) },
    )

    private fun audit(size: Size, artwork: Boolean, sink: MutableMap<String, Map<String, Rect>>, found: MutableList<String>) =
        screen(world(), FakePlatform(artwork = artwork, television = size.television), size.width, size.height, density = size.density) { app ->
            awaitText("Recently Added")
            runOnIdle { app.addProfile(profileName) }
            // The notice that says whose profile it is lies over the page by design, and goes by itself.
            await("the notice to go") { mainClock.advanceTimeBy(1000); texts().none { it.words().startsWith("Watching as") } }
            for ((name, open) in pages(app)) {
                runOnIdle { open() }
                waitForIdle()
                mainClock.advanceTimeBy(1500)
                waitForIdle()
                found += findings(name, size)
                sink["$name ${size.name} artwork=$artwork"] = placed()
                save("worst-$name-${size.name}${if (artwork) "" else "-bare"}")
            }
        }

    @Test
    fun theLongestTextsOverlapNothingAndCutNoWord() {
        val found = mutableListOf<String>()
        for (size in sizes) audit(size, true, mutableMapOf(), found)
        assertTrue(found.isEmpty(), found.size.toString() + " findings:\n" + found.distinct().joinToString("\n"))
    }

    /** What is already on a page does not move when its artwork arrives: the room was kept. */
    @Test
    fun nothingMovesWhenArtworkArrives() {
        val moved = mutableListOf<String>()
        for (size in sizes) {
            val with = mutableMapOf<String, Map<String, Rect>>()
            val without = mutableMapOf<String, Map<String, Rect>>()
            audit(size, true, with, mutableListOf())
            audit(size, false, without, mutableListOf())
            for ((page, before) in without) {
                // Artwork is on the pages of works; the others list sources and settings, whose order is not the same from one world to the next.
                if (page.substringBefore(' ') !in setOf("home", "movies", "shows", "details", "show")) continue
                val after = with[page.replace("artwork=false", "artwork=true")] ?: continue
                for ((words, was) in before) {
                    val now = after[words] ?: continue
                    if (kotlin.math.abs(was.left - now.left) > 1f || kotlin.math.abs(was.top - now.top) > 1f || kotlin.math.abs(was.width - now.width) > 1f || kotlin.math.abs(was.height - now.height) > 1f) {
                        moved += "$page: \"${words.take(40)}\" $was -> $now"
                    }
                }
            }
        }
        assertTrue(moved.isEmpty(), moved.size.toString() + " moved:\n" + moved.distinct().joinToString("\n"))
    }
}
