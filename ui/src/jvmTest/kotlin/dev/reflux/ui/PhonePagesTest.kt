package dev.reflux.ui

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.click
import androidx.compose.ui.test.performTouchInput
import dev.reflux.core.input.InputModality
import dev.reflux.core.input.InputSignal
import dev.reflux.core.source.ConnectionKind
import dev.reflux.library.SourceConnections
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.ViewPanel
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Every page of the phone's interface at the two phone widths in common use, held upright and on its side (UX-25): the page
 * is rendered and saved, no part of it lies outside the window, nothing scrolls sideways by accident, every control can be hit
 * with a finger (a touch area of 48 dp at the least, whatever is drawn), and what opens over a page is a sheet.
 */
@OptIn(ExperimentalTestApi::class)
class PhonePagesTest {
    private class Phone(val name: String, val width: Int, val height: Int) {
        val upright get() = height > width
    }

    private val phones = listOf(
        Phone("360x780", 360, 780), Phone("430x930", 430, 930), Phone("780x360", 780, 360), Phone("930x430", 930, 430),
    )

    /** A page, or what opens over one; [sheet] is the title of what is expected to rise over the page. */
    private class Visit(val name: String, val sheet: String? = null, val open: DesktopComposeUiTest.(dev.reflux.ui.state.AppState, OfflineWorld) -> Unit, val close: DesktopComposeUiTest.(dev.reflux.ui.state.AppState) -> Unit = {})

    private val visits = listOf(
        Visit("home", open = { app, _ -> app.go(Destination.Home) }),
        Visit("movies", open = { app, _ -> app.go(Destination.Movies) }),
        Visit("shows", open = { app, _ -> app.go(Destination.Shows) }),
        Visit("search", open = { app, _ -> app.go(Destination.Search) }),
        Visit("film", open = { app, world -> app.navigator.open(Destination.Details(world.movie("Heat"))) }),
        Visit("show", open = { app, _ -> app.navigator.open(Destination.Details(app.library.shows().first().item.id)) }),
        Visit("sources", open = { app, _ -> app.go(Destination.Sources) }),
        Visit("source", open = { app, _ -> app.navigator.open(Destination.SourceLibrary(app.library.sources().first().id)) }),
        Visit("settings", open = { app, _ -> app.go(Destination.Settings) }),
        Visit("profiles", open = { app, _ -> app.go(Destination.Profiles) }),
        Visit("downloads", open = { app, _ -> app.go(Destination.Downloads) }),
        Visit("about", open = { app, _ -> app.go(Destination.Settings); app.navigator.open(Destination.About) }),
        Visit("add-media", open = { app, _ -> app.go(Destination.Sources); app.navigator.open(Destination.AddSource) }),
        Visit("connect", open = { app, _ -> app.go(Destination.Sources); app.navigator.open(Destination.Connect(ConnectionKind.SERVER)) }),
        Visit("quick-view", sheet = "Quick view", open = { app, world -> app.go(Destination.Movies); app.openQuickView(world.movie("Heat")) }, close = { app -> app.closeQuickView() }),
        Visit("filter-sheet", sheet = "Filter", open = { app, _ -> app.go(Destination.Movies); await("the page's controls") { app.pageControls != null }; app.pageControls!!(ViewPanel.Kind.FILTER) }, close = { app -> app.closeViewPanel() }),
        Visit("offline-sheet", sheet = "Watch offline", open = { app, world -> app.go(Destination.Home); app.reviewDownload(world.movie("Heat")) }, close = { app -> app.offlineOpen = false }),
    )

    /** What a node is called in a failure: what it says, or the tag it carries, and where it is. */
    private fun SemanticsNode.named(): String {
        val said = config.getOrNull(SemanticsProperties.ContentDescription)?.firstOrNull()
            ?: config.getOrNull(SemanticsProperties.Text)?.firstOrNull()?.text
            ?: config.getOrNull(SemanticsProperties.TestTag) ?: config.getOrNull(SemanticsProperties.PaneTitle) ?: "unnamed"
        return "\"${said.take(40)}\" ${boundsInRoot.let { "%.0f,%.0f %.0fx%.0f".format(it.left, it.top, it.width, it.height) }}"
    }

    private fun SemanticsNode.ancestors(): Sequence<SemanticsNode> = generateSequence(parent) { it.parent }

    /** Scrolls sideways where it is, on purpose: a row of cards or tabs, as far as there is more of it than there is room. */
    private fun SemanticsNode.scrollsSideways(): Boolean = config.getOrNull(SemanticsProperties.HorizontalScrollAxisRange)?.let { it.maxValue() > 0f } == true

    private fun DesktopComposeUiTest.everything(): List<SemanticsNode> = onAllNodes(SemanticsMatcher("every node") { true }).fetchSemanticsNodes()

    /** The ways a page is wrong on a phone, as words; empty when it is right. */
    private fun DesktopComposeUiTest.faults(phone: Phone, visit: Visit): List<String> {
        val window = Rect(0f, 0f, phone.width.toFloat(), phone.height.toFloat())
        val nodes = everything().filter { it.config.getOrNull(SemanticsProperties.InvisibleToUser) == null }
        val found = mutableListOf<String>()
        var checked = 0
        var smallest = Float.MAX_VALUE
        for (node in nodes) {
            val at = node.boundsInRoot
            val inRow = node.scrollsSideways() || node.ancestors().any { it.scrollsSideways() }
            if (at.width <= 0f || at.height <= 0f) {
                // A control its row left no room for is not there for anybody: Home's Next and Pause beside ten dots, once.
                val squeezed = node.config.contains(SemanticsActions.OnClick) && (node.size.width == 0 || node.size.height == 0)
                if (squeezed && !inRow) found += "a control without room: ${node.named()}"
                continue
            }
            // Nothing is drawn beyond the sides of the window, but in a row that is made to be scrolled.
            if (!inRow && (at.left < -1f || at.right > window.right + 1f)) found += "outside the window: ${node.named()}"
            // A control is hit with a finger: its touch area is at least 48 dp each way, as it is where it is in the window.
            val pressable = node.config.contains(SemanticsActions.OnClick) && node.config.getOrNull(SemanticsProperties.Disabled) == null
            val touch = node.touchBoundsInRoot
            val seen = touch.overlaps(window)
            val outsideRow = !(node.ancestors().any { it.scrollsSideways() } && (touch.left < 0f || touch.right > window.right))
            if (pressable && seen && outsideRow) { checked++; smallest = minOf(smallest, touch.width, touch.height) }
            if (pressable && seen && outsideRow && (touch.width < 47.5f || touch.height < 47.5f)) found += "touch area under 48 dp: ${node.named()} (touch ${"%.0f x %.0f".format(touch.width, touch.height)})"
            // Not a page that scrolls sideways: a row that does is a row, not the page.
            if (node.scrollsSideways() && at.height > window.height * 0.7f && at.width > window.width * 0.9f) found += "the page scrolls sideways: ${node.named()}"
        }
        println("PHONE CHECKED ${visit.name} at ${phone.name}: $checked touch targets, the smallest ${"%.0f".format(smallest)} dp")
        if (checked == 0) found += "no touch target was found to measure"
        visit.sheet?.let { title ->
            val sheet = nodes.firstOrNull { it.config.getOrNull(SemanticsProperties.PaneTitle)?.startsWith(title) == true }
            if (sheet == null) found += "no sheet \"$title\" was drawn"
            else {
                val at = sheet.boundsInRoot
                // The offline sheet rises from the bottom above the navigation bar (10 + 56 + 12 dp), which stays in reach; on its side it hangs from the top of the page.
                val gap = if (title == "Watch offline" && phone.upright) 80f else 1f
                val bottom = at.bottom >= window.bottom - gap
                val side = at.right >= window.right - 1f && at.top <= 1f && at.bottom >= window.bottom - 1f
                val hanging = title == "Watch offline" && !phone.upright
                if (!hanging && !(bottom && (phone.upright || at.width >= window.width * 0.5f)) && !(!phone.upright && side)) found += "not a sheet from the bottom (${"%.0f,%.0f %.0fx%.0f".format(at.left, at.top, at.width, at.height)} in $window)"
                if (phone.upright && at.width < window.width * 0.88f) found += "a sheet that is not the width of the phone (${at.width})"
                if (at.left < -1f || at.right > window.right + 1f || at.top < -1f) found += "the sheet is outside the window: $at"
            }
        }
        return found
    }

    /** Every page in turn on [phone], held by a finger, with [bars] around the window as an Android shell would pass them; [look] is called with each, drawn. */
    private fun tour(phone: Phone, bars: SystemBars = SystemBars.None, look: DesktopComposeUiTest.(Visit) -> Unit) {
        val world = OfflineWorld()
        val platform = dev.reflux.ui.FakePlatform(
            offline = world.offline, docksVideo = true,
            connections = SourceConnections(world.world.library, world.world.registry, listOf(HomeNetwork.server, HomeNetwork.share)),
        )
        screen(world.world, platform, width = phone.width, height = phone.height, bars = bars) { app ->
            with(world) { begin(app) }
            awaitText("Play")
            // A finger is what is used: the layout is the one a touch gives.
            runOnIdle { app.onSignal(InputSignal.Touch) }
            waitForIdle()
            assertEquals(InputModality.TOUCH, app.input.modality)
            for (visit in visits) {
                runOnIdle { app.go(Destination.Home); app.closeViewPanel(); app.closeQuickView(); app.offlineOpen = false }
                waitForIdle()
                runOnIdle { with(visit) { open(app, world) } }
                waitForIdle()
                mainClock.advanceTimeBy(1_200)
                waitForIdle()
                if (visit.sheet != null) await("the sheet \"${visit.sheet}\"") { everything().any { it.config.getOrNull(SemanticsProperties.PaneTitle)?.startsWith(visit.sheet) == true } }
                mainClock.advanceTimeBy(600)
                waitForIdle()
                look(visit)
                runOnIdle { with(visit) { close(app) } }
            }
        }
    }

    @Test
    fun everyPageOfThePhoneIsWhole() {
        val failures = linkedMapOf<String, List<String>>()
        for (phone in phones) tour(phone) { visit ->
            save("phone-${visit.name}-${phone.name}")
            val found = faults(phone, visit)
            if (found.isNotEmpty()) failures["${visit.name} at ${phone.name}"] = found.distinct()
        }
        println("PHONE FAULTS ${failures.size}")
        failures.forEach { (where, what) -> println("PHONE FAULT $where: ${what.joinToString("; ")}") }
        assertTrue(failures.isEmpty(), failures.entries.joinToString("\n") { (where, what) -> "$where:\n  " + what.joinToString("\n  ") })
    }

    /** What an Android phone puts around the window: a status bar (a notch in it), a gesture bar or three buttons, and a cut-out on one side when it lies on its side. */
    private class Surround(val name: String, val phone: Phone, val bars: SystemBars)

    private val surrounds = listOf(
        Surround("upright, gestures", phones[0], SystemBars(top = 44.dp, bottom = 24.dp)),
        Surround("upright, three buttons", phones[1], SystemBars(top = 40.dp, bottom = 48.dp)),
        Surround("on its side, cut-out at the left", phones[2], SystemBars(top = 24.dp, bottom = 24.dp, start = 48.dp)),
        Surround("on its side, cut-out at the right", phones[3], SystemBars(top = 24.dp, bottom = 24.dp, end = 48.dp)),
    )

    /**
     * AC-UX-27-1 on the JVM: with the system's bars passed as an Android shell passes them, no control lies under the status bar, a cut-out,
     * or (what does not scroll) the gesture bar or the buttons, on any page, held both ways. What scrolls may pass beneath the bar below it,
     * as it does beneath the floating navigation. Where the real bars and cut-outs are is for a device to say.
     */
    @Test
    fun noControlLiesUnderASystemBarOrACutOut() {
        val failures = linkedMapOf<String, List<String>>()
        for (case in surrounds) tour(case.phone, case.bars) { visit ->
            val phone = case.phone
            val density = 1f
            val top = case.bars.top.value * density
            val bottom = phone.height - case.bars.bottom.value * density
            val start = case.bars.start.value * density
            val end = phone.width - case.bars.end.value * density
            val found = mutableListOf<String>()
            val nodes = everything().filter { it.config.getOrNull(SemanticsProperties.InvisibleToUser) == null }
            save("bars-${visit.name}-${case.phone.name}-${case.bars.start.value.toInt()}-${case.bars.end.value.toInt()}")
            for (node in nodes) {
                if (!node.config.contains(SemanticsActions.OnClick) || node.config.getOrNull(SemanticsProperties.Disabled) != null) continue
                val at = node.touchBoundsInRoot
                // A control that is not placed (clipped away: a pager's arrows with one page) is nowhere.
                if (at.width <= 0f || at.height <= 0f || node.boundsInRoot.width <= 0f || node.boundsInRoot.height <= 0f) continue
                val window = Rect(0f, 0f, phone.width.toFloat(), phone.height.toFloat())
                if (!at.overlaps(window)) continue
                val inRow = node.ancestors().any { it.scrollsSideways() }
                val inList = node.ancestors().any { it.config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)?.let { r -> r.maxValue() > 0f } == true }
                // Beneath the status bar, whatever scrolls: at rest the page begins below it.
                if (at.top < top - 1f && !inList) found += "under the status bar: ${node.named()}"
                if (!inRow && at.left < start - 1f) found += "under the start edge or its cut-out: ${node.named()}"
                if (!inRow && at.right > end + 1f) found += "under the end edge or its cut-out: ${node.named()}"
                if (!inList && at.bottom > bottom + 1f) found += "under the gesture bar or the buttons: ${node.named()}"
            }
            if (found.isNotEmpty()) failures["${visit.name}, ${case.name}"] = found.distinct()
        }
        println("BARS FAULTS ${failures.size}")
        failures.forEach { (where, what) -> println("BARS FAULT $where: ${what.joinToString("; ")}") }
        assertTrue(failures.isEmpty(), failures.entries.joinToString("\n") { (where, what) -> "$where:\n  " + what.joinToString("\n  ") })
    }

    /**
     * AC-UX-25-3: what a long press does is done another way too. The one long press there is opens a card's Quick View; every action
     * in it (play, mark watched, favourite, download) is on the work's page, which a tap opens. Nothing else is reached by a long
     * press, a right-click excepted, nor by a gesture that has no button: a pull to refresh has Sources' "Refresh".
     */
    @Test
    fun whatALongPressDoesIsDoneAnotherWayToo() {
        val roots = listOf("ui/src/commonMain", "ui/src/androidMain", "android/app/src/main", "desktop/app/src/main").map { java.io.File(repository(), it) }.filter { it.isDirectory }
        val tokens = Regex("""onLongClick|onLongPress|combinedClickable|detectTapGestures\s*\(\s*onLongPress|onContext\s*=""")
        val using = roots.flatMap { root -> root.walkTopDown().filter { it.extension == "kt" }.toList() }
            .filter { file -> file.readLines().any { line -> !line.trimStart().startsWith("//") && !line.trimStart().startsWith("*") && !line.trimStart().startsWith("import") && tokens.containsMatchIn(line) } }
            .map { it.name }.toSortedSet()
        // Controls.kt makes the contextual action; Artwork.kt and SearchScreen.kt give it to cards and to Search's results, and
        // EpisodeCard.kt to New Episodes' wide cards (HOME-12): the same Quick View, whose every action a tap's Details page also has.
        // PhoneEpisodes.kt and EpisodeRows.kt give an episode's row the sheet its own "More" button opens (EpisodePageTest follows
        // the wide row's); SeasonSwitch.kt gives a season's
        // tab or button the season's sheet, which its "More for" button beside them opens too (SeasonMarksTest follows both).
        // RefluxApp.kt gives a pinned row its menu, which its "Options" button opens too, and Arrange navigation has all that is in it
        // (PinsUiTest). DownloadsScreen.kt gives a kept copy the menu of the "Options" button beside it (DownloadsUiTest).
        assertEquals(
            sortedSetOf("Artwork.kt", "Controls.kt", "DownloadsScreen.kt", "EpisodeCard.kt", "EpisodeRows.kt", "PhoneEpisodes.kt", "RefluxApp.kt", "SearchScreen.kt", "SeasonSwitch.kt"), using,
            "a long press is somewhere new: it needs another way too",
        )
        screen(populated(), width = 360, height = 780) { app ->
            awaitText("Play")
            runOnIdle { app.onSignal(InputSignal.Touch); app.go(Destination.Movies) }
            awaitText("Alien, 1979")
            val card = androidx.compose.ui.test.hasContentDescription("Alien, 1979", substring = true)
            onNode(card).performTouchInput { longClick() }
            await("Quick View from a long press") { app.quickView != null }
            val quick = listOf("Play", "Mark as watched", "Add to favorites").map { it to saysAnywhere(it) }
            runOnIdle { app.closeQuickView() }
            waitForIdle()
            onNode(card).performTouchInput { click() }
            await("the work's page from a tap") { app.navigator.current is Destination.Details }
            awaitText("Add to favorites")
            for ((action, inQuickView) in quick) assertTrue(!inQuickView || saysAnywhere(action), "\"$action\" is in Quick View and on the page")
        }
    }

    private fun repository(): java.io.File = generateSequence(java.io.File("").absoluteFile) { it.parentFile }.first { java.io.File(it, "settings.gradle.kts").isFile }
}
