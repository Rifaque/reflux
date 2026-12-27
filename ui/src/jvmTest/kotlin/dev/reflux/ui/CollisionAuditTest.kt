package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onAllNodesWithText
import dev.reflux.core.input.ControllerFamily
import dev.reflux.core.input.GamepadButton
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import java.io.File
import androidx.compose.ui.graphics.toAwtImage
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * RC 1 Part 2, H2 to H4: the application-wide focus collision audit ([B-144](docs/BETA-BUG-TRACKER.md)). Focus is walked through
 * every screen by a controller (and a remote on a television), at the interface's normal size and its largest, with every focus
 * ring drawn in a colour nothing else in the app uses ([dev.reflux.ui.components.FocusRingProbe]), so the ring each control
 * draws is read exactly from the rendered frame. A ring is a COLLISION when it is drawn over another control on its own layer
 * (the page, or the chrome floating over it) that is neither the focused one nor inside or around it; CLIPPED when it is short
 * of its control on one side only (its container cut it; a ring drawn inside a larger target is in by the same on every side);
 * and a page control is OBSCURED when it has focus under the floating chrome. Visual bounds are measured apart from the hit
 * target, which is never shrunk to pass. The matrix of what was walked is written to `build/collision/matrix.txt`, and each
 * finding's frame, marked, to `build/collision/evidence/`.
 */
@OptIn(ExperimentalTestApi::class)
abstract class FocusRingAudit {
    private data class Row(val layout: String, val screen: String, val control: String, val input: String, val finding: String)

    private val rows = mutableListOf<Row>()

    private fun DesktopComposeUiTest.press(app: AppState, button: GamepadButton) {
        runOnIdle { app.onGamepadButton(button, ControllerFamily.XBOX) }
        mainClock.advanceTimeBy(400)
        waitForIdle()
    }

    private fun DesktopComposeUiTest.focused(): SemanticsNode? = onAllNodes(isFocused()).fetchSemanticsNodes().firstOrNull()

    private fun SemanticsNode.name(): String =
        config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            ?: config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
            ?: children.firstNotNullOfOrNull { it.config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text }
            ?: "(unnamed #$id)"

    private fun SemanticsNode.ancestors(): Set<Int> = generateSequence(parent) { it.parent }.map { it.id }.toSet()

    private fun SemanticsNode.descendants(): Set<Int> = children.flatMap { listOf(it.id) + it.descendants() }.toSet()

    /** The frame, and where in it a focus ring is drawn: the probe's colour, which nothing else in the app uses. */
    private class Picture(val image: androidx.compose.ui.graphics.ImageBitmap) {
        private val pixels = image.toPixelMap()
        val width get() = pixels.width
        val height get() = pixels.height

        /** The probe's magenta, blended at the ring's edges with whatever is under it. Read only near the control. */
        fun ring(x: Int, y: Int): Boolean {
            val c = pixels[x, y]
            return c.green < 0.12f && c.red > 0.5f && c.blue > 0.5f && kotlin.math.abs(c.red - c.blue) < 0.2f
        }
    }

    private fun DesktopComposeUiTest.picture(): Picture {
        waitForIdle()
        return Picture(captureToImage())
    }

    /** Whether a node is in the page, which scrolls, rather than in the chrome that floats over it; the navigation scrolls too, and is chrome. */
    private fun SemanticsNode.inPage(): Boolean =
        generateSequence(parent) { it.parent }.none { it.config.getOrNull(SemanticsProperties.TestTag) == NAVIGATION_RAIL } && generateSequence(parent) { it.parent }.any { SemanticsProperties.VerticalScrollAxisRange in it.config || SemanticsProperties.HorizontalScrollAxisRange in it.config }

    /**
     * Where a node is drawn, not clipped by what holds it ([SemanticsNode.boundsInRoot] is). Its position is where the lift
     * puts it, its size is before the lift: the lift's scale is the drawn bounds' over the size, on whichever side is not cut.
     */
    private fun SemanticsNode.laidOut(): Rect {
        val scale = maxOf(1f, boundsInRoot.width / size.width.coerceAtLeast(1), boundsInRoot.height / size.height.coerceAtLeast(1))
        return Rect(positionInRoot, androidx.compose.ui.geometry.Size(size.width * scale, size.height * scale))
    }

    /**
     * Walks focus through what is shown with [moves] (a sweep of the directions), measuring the ring of every control focus
     * reaches, once each: a COLLISION is a ring drawn over another control; CLIPPED is a ring missing on a side, cut by
     * what holds the control or by the window; OBSCURED is a control in the page with focus under chrome floating over it.
     */
    private fun DesktopComposeUiTest.walk(app: AppState, layout: String, screen: String, input: String, moves: List<GamepadButton>) {
        val seen = mutableSetOf<String>()
        for (move in moves) {
            press(app, move)
            val node = focused() ?: continue
            val name = node.name()
            if (!seen.add(name)) continue
            val target = node.laidOut()
            val now = picture()
            val reach = 14f
            val x0 = (target.left - reach).toInt().coerceAtLeast(0); val x1 = (target.right + reach).toInt().coerceAtMost(now.width - 1)
            val y0 = (target.top - reach).toInt().coerceAtLeast(0); val y1 = (target.bottom + reach).toInt().coerceAtMost(now.height - 1)
            val ring = mutableListOf<Pair<Int, Int>>()
            for (y in y0..y1) for (x in x0..x1) if (now.ring(x, y)) ring += x to y
            if (ring.isEmpty()) {
                rows += Row(layout, screen, name, input, "no ring (lit by its own fill or glow)")
                continue
            }
            val box = Rect(ring.minOf { it.first }.toFloat(), ring.minOf { it.second }.toFloat(), ring.maxOf { it.first } + 1f, ring.maxOf { it.second } + 1f)
            val related = node.ancestors() + node.descendants() + node.id
            val pane = generateSequence(node.parent) { it.parent }.firstOrNull { SemanticsProperties.PaneTitle in it.config }?.id
            val others = onAllNodes(SemanticsMatcher("a control") { SemanticsActions.OnClick in it.config }, useUnmergedTree = true).fetchSemanticsNodes()
                .filter { it.id !in related && !it.boundsInRoot.isEmpty && it.boundsInRoot.width > 4f }
                // In a pane over the page (Quick View), what is under it is not beside it: only the pane's own controls are neighbours.
                .filter { other -> pane == null || pane in other.ancestors() }
                // A control that holds the focused one (a card's row, a panel that is a button) is its container, not a neighbour.
                .filterNot { other -> other.boundsInRoot.let { it.left <= target.left + 1 && it.top <= target.top + 1 && it.right >= target.right - 1 && it.bottom >= target.bottom - 1 } }
            // The page scrolls beneath chrome that floats over it (the top row, the bar, a page's Back). Beside it, on its own
            // layer, a ring must not cross another control; a control in the page must not have focus under the chrome; the
            // chrome's own ring over the page beneath it is how floating chrome is drawn.
            val inPage = node.inPage()
            val covered = others.filter { other ->
                other.inPage() == inPage && other.boundsInRoot.deflate(1f).let { b -> ring.count { (x, y) -> x + 0.5f in b.left..b.right && y + 0.5f in b.top..b.bottom } > 3 }
            }
            val over = if (!inPage) emptyList() else others.filter { other ->
                !other.inPage() && other.boundsInRoot.intersect(target).let { it.width > 2f && it.height > 2f }
            }
            // A ring goes all the way round, as far from the control on one side as on the other: drawn inside a larger target
            // (H1's inset) it is in by the same on every side. Short on one side only (3 px for rounding), it is cut there.
            val left = box.left - target.left; val right = target.right - box.right
            val top = box.top - target.top; val bottom = target.bottom - box.bottom
            val missing = buildList {
                if (left > right + 3) add("left")
                if (right > left + 3) add("right")
                if (top > bottom + 3) add("top")
                if (bottom > top + 3) add("bottom")
            }
            val finding = when {
                covered.isNotEmpty() -> "COLLISION: covers " + covered.joinToString { it.name() }
                over.isNotEmpty() -> "OBSCURED: under " + over.joinToString { it.name() }
                missing.isNotEmpty() -> "CLIPPED: no ring on its ${missing.joinToString()} (ring $box, control $target)"
                else -> "ok"
            }
            rows += Row(layout, screen, name, input, finding)
            if (finding != "ok") evidence(now, ring, target, (covered + over).map { it.boundsInRoot }, "$layout-$screen-$name")
        }
    }

    /** The frame with the finding marked (ring cyan, control green, what it covers red), in build/collision/evidence/. */
    private fun evidence(now: Picture, ring: List<Pair<Int, Int>>, target: Rect, covered: List<Rect>, name: String) {
        val out = now.image.toAwtImage().let { source ->
            java.awt.image.BufferedImage(source.width, source.height, java.awt.image.BufferedImage.TYPE_INT_RGB).also { it.createGraphics().drawImage(source, 0, 0, null) }
        }
        for ((x, y) in ring) out.setRGB(x, y, 0x00FFFF)
        val g = out.createGraphics()
        g.color = java.awt.Color.GREEN
        g.drawRect(target.left.toInt(), target.top.toInt(), target.width.toInt(), target.height.toInt())
        g.color = java.awt.Color.RED
        for (r in covered) g.drawRect(r.left.toInt(), r.top.toInt(), r.width.toInt(), r.height.toInt())
        g.dispose()
        val file = File("build/collision/evidence").apply { mkdirs() }.resolve(name.replace(Regex("[^A-Za-z0-9 ,.-]"), "_").take(120) + ".png")
        javax.imageio.ImageIO.write(out, "png", file)
    }

    private val sweep = List(6) { GamepadButton.DPAD_DOWN } + List(5) { GamepadButton.DPAD_RIGHT } + List(3) { GamepadButton.DPAD_DOWN } +
        List(4) { GamepadButton.DPAD_LEFT } + List(6) { GamepadButton.DPAD_UP }

    /**
     * Two screens each, so that one walk stays well inside the harness's five minutes (the test body's limit,
     * `kotlinx.coroutines.test.default_timeout` in ui/build.gradle.kts; the harness's own timeout argument does not raise
     * it) on hosted Linux, which runs the walk three to five times as slowly as Windows. Together they are the twelve screens.
     */
    protected enum class Part(vararg val screens: String) {
        HOME_AND_MOVIES("Home", "Movies"),
        SHOWS_AND_SEARCH("Shows", "Search"),
        DETAILS("Details: film", "Details: show"),
        QUICK_VIEW_AND_IDENTIFY("Quick View", "Identify"),
        SOURCES_AND_PROFILES("Sources", "Profiles"),
        SETTINGS_AND_PLAYER("Settings", "Player"),
    }

    protected fun DesktopComposeUiTest.screens(app: AppState, layout: String, input: String, part: Part) {
        val film = app.library.movies().first { it.item.title == "Heat" }.item.id
        val show = app.library.shows().first { it.item.title == "Breaking Bad" }.item.id
        fun audit(screen: String, open: () -> Unit, ready: () -> Boolean, moves: List<GamepadButton> = sweep) {
            if (screen !in part.screens) return
            runOnIdle { open() }
            await(screen) { ready() }
            mainClock.advanceTimeBy(600)
            walk(app, layout, screen, input, moves)
        }
        audit("Home", { app.go(Destination.Home) }, { saysAnywhere("Recently Added") })
        audit("Movies", { app.go(Destination.Movies) }, { onAllNodesWithText(" titles", substring = true).fetchSemanticsNodes().isNotEmpty() && !saysAnywhere("Recently Added") })
        audit("Shows", { app.go(Destination.Shows) }, { saysAnywhere("Breaking Bad") && !saysAnywhere("Recently Added") })
        audit("Search", { app.go(Destination.Search); app.searchQuery = "the" }, { saysAnywhere("The Matrix") })
        audit("Details: film", { app.navigator.open(Destination.Details(film)) }, { saysAnywhere("Mark as watched") })
        audit("Details: show", { app.navigator.open(Destination.Details(show)) }, { saysAnywhere("Season 1") })
        audit("Quick View", { app.go(Destination.Home); app.openQuickView(film) }, {
            onAllNodes(SemanticsMatcher("Quick view") { it.config.getOrNull(SemanticsProperties.PaneTitle) == "Quick view" }).fetchSemanticsNodes().isNotEmpty()
        })
        if (part == Part.QUICK_VIEW_AND_IDENTIFY) runOnIdle { app.closeQuickView() }
        audit("Identify", { app.navigator.open(Destination.Identify(app.library.movies().first { it.item.title == "Dune" }.item.id)) }, { saysAnywhere("1984") })
        audit("Sources", { app.go(Destination.Sources) }, { saysAnywhere("Add media") })
        audit("Profiles", { app.go(Destination.Profiles) }, { saysAnywhere("Add a profile") })
        audit("Settings", { app.go(Destination.Settings) }, { saysAnywhere("Appearance") })
        audit("Player", { app.play(film) }, { saysAnywhere("Timeline") }, listOf(GamepadButton.FACE_NORTH) + List(3) { GamepadButton.DPAD_DOWN } + List(8) { GamepadButton.DPAD_RIGHT } + List(8) { GamepadButton.DPAD_LEFT })
    }

    /** Runs [audit] with every ring drawn in the probe's colour, and puts the rings back as they are afterwards. */
    protected fun probed(audit: () -> Unit) {
        dev.reflux.ui.components.FocusRingProbe.color = androidx.compose.ui.graphics.Color(1f, 0f, 1f)
        try { audit() } finally { dev.reflux.ui.components.FocusRingProbe.color = null }
    }

    protected fun report() {
        val text = rows.joinToString("\n") { "${it.layout} | ${it.screen} | ${it.control} | ${it.input} | ${it.finding}" }
        File("build/collision").apply { mkdirs() }.resolve("matrix.txt").appendText(text + "\n")
        val bad = rows.filter { it.finding.startsWith("COLLISION") || it.finding.startsWith("CLIPPED") || it.finding.startsWith("OBSCURED") }
        println("COLLISION-AUDIT ${rows.size} controls measured, ${bad.size} findings")
        bad.forEach { println("COLLISION-AUDIT $it") }
        assertTrue(bad.isEmpty(), "focus light that covers a neighbour or is cut short:\n" + bad.joinToString("\n"))
    }
}

/** The audit at a desk, at 100 % and at the largest interface size (H2 to H4, B-144). */
@OptIn(ExperimentalTestApi::class)
class CollisionAuditTest : FocusRingAudit() {
    private fun desk(part: Part, largest: Boolean) {
        probed {
            screen(populated()) { app ->
                awaitText("Recently Added")
                val scale = if (largest) dev.reflux.ui.state.UI_SCALES.max() else 100
                if (largest) {
                    runOnIdle { app.setUiScale(scale) }
                    waitForIdle()
                }
                screens(app, "desktop 1440x900, $scale %", "controller", part)
            }
        }
        report()
    }

    @Test fun aDeskAtNormalSizeHomeAndMovies() = desk(Part.HOME_AND_MOVIES, largest = false)

    @Test fun aDeskAtNormalSizeShowsAndSearch() = desk(Part.SHOWS_AND_SEARCH, largest = false)

    @Test fun aDeskAtNormalSizeDetails() = desk(Part.DETAILS, largest = false)

    @Test fun aDeskAtNormalSizeQuickViewAndIdentify() = desk(Part.QUICK_VIEW_AND_IDENTIFY, largest = false)

    @Test fun aDeskAtNormalSizeSourcesAndProfiles() = desk(Part.SOURCES_AND_PROFILES, largest = false)

    @Test fun aDeskAtNormalSizeSettingsAndPlayer() = desk(Part.SETTINGS_AND_PLAYER, largest = false)

    @Test fun aDeskAtTheLargestInterfaceSizeHomeAndMovies() = desk(Part.HOME_AND_MOVIES, largest = true)

    @Test fun aDeskAtTheLargestInterfaceSizeShowsAndSearch() = desk(Part.SHOWS_AND_SEARCH, largest = true)

    @Test fun aDeskAtTheLargestInterfaceSizeDetails() = desk(Part.DETAILS, largest = true)

    @Test fun aDeskAtTheLargestInterfaceSizeQuickViewAndIdentify() = desk(Part.QUICK_VIEW_AND_IDENTIFY, largest = true)

    @Test fun aDeskAtTheLargestInterfaceSizeSourcesAndProfiles() = desk(Part.SOURCES_AND_PROFILES, largest = true)

    @Test fun aDeskAtTheLargestInterfaceSizeSettingsAndPlayer() = desk(Part.SETTINGS_AND_PLAYER, largest = true)
}

/** The audit on a television by remote, and on a tablet and a phone by controller (H2 to H4, B-144). */
@OptIn(ExperimentalTestApi::class)
class CollisionAuditDevicesTest : FocusRingAudit() {
    private fun device(layout: String, input: String, part: Part, width: Int, height: Int, platform: FakePlatform = FakePlatform()) {
        probed {
            screen(populated(), platform, width = width, height = height) { app ->
                awaitText("Recently Added")
                screens(app, layout, input, part)
            }
        }
        report()
    }

    private fun television(part: Part) = device("television 1920x1080", "remote", part, 1920, 1080, FakePlatform(television = true))
    private fun tablet(part: Part) = device("tablet 1180x820 (rail)", "controller", part, 1180, 820)
    private fun phone(part: Part) = device("phone 412x915", "controller", part, 412, 915)

    @Test fun aTelevisionByRemoteHomeAndMovies() = television(Part.HOME_AND_MOVIES)

    @Test fun aTelevisionByRemoteShowsAndSearch() = television(Part.SHOWS_AND_SEARCH)

    @Test fun aTelevisionByRemoteDetails() = television(Part.DETAILS)

    @Test fun aTelevisionByRemoteQuickViewAndIdentify() = television(Part.QUICK_VIEW_AND_IDENTIFY)

    @Test fun aTelevisionByRemoteSourcesAndProfiles() = television(Part.SOURCES_AND_PROFILES)

    @Test fun aTelevisionByRemoteSettingsAndPlayer() = television(Part.SETTINGS_AND_PLAYER)

    @Test fun aTabletByControllerHomeAndMovies() = tablet(Part.HOME_AND_MOVIES)

    @Test fun aTabletByControllerShowsAndSearch() = tablet(Part.SHOWS_AND_SEARCH)

    @Test fun aTabletByControllerDetails() = tablet(Part.DETAILS)

    @Test fun aTabletByControllerQuickViewAndIdentify() = tablet(Part.QUICK_VIEW_AND_IDENTIFY)

    @Test fun aTabletByControllerSourcesAndProfiles() = tablet(Part.SOURCES_AND_PROFILES)

    @Test fun aTabletByControllerSettingsAndPlayer() = tablet(Part.SETTINGS_AND_PLAYER)

    @Test fun aPhoneByControllerHomeAndMovies() = phone(Part.HOME_AND_MOVIES)

    @Test fun aPhoneByControllerShowsAndSearch() = phone(Part.SHOWS_AND_SEARCH)

    @Test fun aPhoneByControllerDetails() = phone(Part.DETAILS)

    @Test fun aPhoneByControllerQuickViewAndIdentify() = phone(Part.QUICK_VIEW_AND_IDENTIFY)

    @Test fun aPhoneByControllerSourcesAndProfiles() = phone(Part.SOURCES_AND_PROFILES)

    @Test fun aPhoneByControllerSettingsAndPlayer() = phone(Part.SETTINGS_AND_PLAYER)
}
