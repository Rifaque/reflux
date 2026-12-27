package dev.reflux.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.dp
import dev.reflux.design.FormFactor
import dev.reflux.design.TypeScale
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ButtonStyle
import dev.reflux.ui.components.Chip
import dev.reflux.ui.components.Icon
import dev.reflux.ui.components.Tab
import dev.reflux.ui.screens.Option
import dev.reflux.ui.screens.StepRow
import dev.reflux.ui.screens.SwitchRow
import dev.reflux.ui.state.Destination
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.RefluxColors
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.Typography
import java.io.File
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * The type and spacing rules of UX-AND-DESIGN-SPECIFICATION that were read and not measured (UX-17): TY-04, 05, 07, 09, 10, 14,
 * 17 and SP-01, 02, 06, 07. Each that can be measured is, over the tokens or over the real components and pages. TY-07, TY-10
 * and TY-14 are exceptions, and what makes each an exception is checked here too, so a reason that stops being true is noticed.
 * Reflux ships no font of its own, so what depends on the system's font is asked for, not drawn by this test.
 */
@OptIn(ExperimentalTestApi::class)
class TypographyRulesTest {
    private fun repository(): File = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").isFile }

    // ---- TY-05: headlines are tighter than body text ------------------------------------------------------------

    @Test
    fun ty05_headlinesAreTighterThanBodyText() {
        val headlines = listOf(TypeScale.display(FormFactor.PHONE), TypeScale.display(FormFactor.TV), TypeScale.display(FormFactor.DESKTOP), TypeScale.pageTitle, TypeScale.sectionTitle)
        for (spec in headlines) assertTrue(spec.lineHeight < TypeScale.body.lineHeight && spec.lineHeight < TypeScale.bodyStrong.lineHeight, "$spec is tighter than body text")
        // The smaller the headline, the more room it is given, never less than the one above it.
        assertTrue(TypeScale.display(FormFactor.DESKTOP).lineHeight <= TypeScale.pageTitle.lineHeight && TypeScale.pageTitle.lineHeight <= TypeScale.sectionTitle.lineHeight)
        // And it is what is drawn: the style a screen takes from [Typography].
        for (scale in listOf(1f, 1.1f)) {
            val type = Typography(scale)
            for (headline in listOf(type.display, type.headline, type.title)) {
                assertTrue(headline.lineHeight.value / headline.fontSize.value < type.body.lineHeight.value / type.body.fontSize.value, "a headline at $scale is tighter than the body")
            }
        }
    }

    // ---- TY-07, TY-10, TY-14: the exceptions, with what makes them exceptions -----------------------------------

    /** Why each is not applied; asserted below against what the toolkit and the type scale do. */
    private val exceptions = mapOf(
        "TY-07" to "Compose trims a text box to the font's ascent and descent only (LineHeightStyle.Trim); there is no trim to the height of capitals or to the baseline that the rule means. Rows and cards reserve whole line boxes instead, so one row never differs in height from another (TY-15).",
        "TY-10" to "A headline's size steps with the form factor (phone, television, the rest), not continuously with the window: each of those layouts is held at the six review sizes, and a window that is dragged must not reflow its titles. The viewer's own text size scales every role continuously.",
        "TY-14" to "The desktop toolkit draws no hyphenation (Hyphens.Auto is ignored) and a narrow column of words is avoided by layout instead (SP-04: a description goes beneath its controls). Titles are one line with an ending or a middle ellipsis.",
    )

    @Test
    fun theExceptionsAreRecordedWithTheirReasons() {
        assertEquals(setOf("TY-07", "TY-10", "TY-14"), exceptions.keys)
        assertTrue(exceptions.values.all { it.length > 80 })
    }

    @Test
    fun ty10_aHeadlineStepsWithTheFormFactorAndNotWithTheWindow() {
        val sizes = FormFactor.entries.map { TypeScale.display(it).size }.toSet()
        assertTrue(sizes.size in 2..3, "the display size has a step per form factor: $sizes")
        // A page's own title is one size at every window size.
        assertEquals(1, FormFactor.entries.map { Typography(1f, it).headline.fontSize.value }.toSet().size)
        // The viewer's text size does scale every role, continuously.
        val big = Typography(1f).body.fontSize.value
        assertTrue(Typography(1.1f).body.fontSize.value > big)
    }

    @Test
    fun ty14_theDesktopToolkitDoesNotHyphenate() = androidx.compose.ui.test.runDesktopComposeUiTest(300, 300) {
        var layout: TextLayoutResult? = null
        setContent {
            Box(Modifier.width(70.dp)) {
                androidx.compose.foundation.text.BasicText("Internationalization characteristically", style = TextStyle(hyphens = Hyphens.Auto, lineBreak = LineBreak.Paragraph), onTextLayout = { layout = it })
            }
        }
        waitForIdle()
        val result = layout!!
        val lines = (0 until result.lineCount).map { result.layoutInput.text.text.substring(result.getLineStart(it), result.getLineEnd(it)).trimEnd() }
        assertTrue(lines.size > 1, "the words are in a narrow column: $lines")
        assertTrue(lines.none { it.endsWith("-") }, "Hyphens.Auto hyphenates nothing on the desktop toolkit: $lines")
    }

    @Test
    fun ty07_composeTrimsToAscentAndDescentOnly() {
        // The trims there are: nothing, the first line's top, the last line's bottom, both. None is to the capitals or to the baseline.
        val offered = androidx.compose.ui.text.style.LineHeightStyle.Trim.Companion::class.java.methods.map { it.name.removePrefix("get").removePrefix("get-") }.filter { it.isNotEmpty() }
        assertTrue(offered.any { it.startsWith("Both") } && offered.any { it.startsWith("None") }, "the trims the toolkit has: $offered")
        assertEquals(emptyList(), offered.filter { it.contains("Cap", true) || it.contains("Alphabetic", true) || it.contains("Baseline", true) }, "no trim to the capitals: $offered")
    }

    // ---- TY-04: a state never adds weight or an underline ------------------------------------------------------

    @Test
    fun ty04_noStateChoosesAWeightOrAnUnderline() {
        val sources = File(repository(), "ui/src/commonMain").walkTopDown().filter { it.extension == "kt" }.toList()
        assertTrue(sources.size > 20, "the sources are where this test looks")
        val rule = Regex("""TextDecoration|fontWeight\s*=\s*(if|when)|FontWeight\(\s*(if|when)|FontWeight\.\w+\s+else|else\s+FontWeight""")
        val state = Regex("""(if|when)\s*\(\s*(selected|active|focused|hovered|pressed|on|checked|current|chosen)\b[^)]*\)[^\n]*(bodyStrong|captionStrong|FontWeight)""")
        val found = sources.flatMap { file ->
            file.readLines().withIndex().filterNot { (_, text) -> text.trimStart().let { it.startsWith("//") || it.startsWith("*") || it.startsWith("/*") || it.startsWith("import ") } }
                .filter { (_, text) -> rule.containsMatchIn(text) || state.containsMatchIn(text) }.map { (at, text) -> "${file.name}:${at + 1} ${text.trim().take(120)}" }
        }
        assertEquals(emptyList(), found, "no state makes text heavier or underlined")
    }

    private fun DesktopComposeUiTest.node(tag: String): SemanticsNode = onNodeWithTag(tag).fetchSemanticsNode()

    @Test
    fun ty04_aSelectedTabAndAnUnselectedOneTakeTheSameRoom() = component(width = 500, height = 200, content = {
        Row(Modifier.padding(10.dp)) {
            Box(Modifier.testTag("rest")) { Tab("Season 12", false, onClick = {}) }
            Box(Modifier.testTag("on")) { Tab("Season 12", true, onClick = {}) }
            Box(Modifier.testTag("compact-rest")) { Tab("Versions", false, compact = true, onClick = {}) }
            Box(Modifier.testTag("compact-on")) { Tab("Versions", true, compact = true, onClick = {}) }
        }
    }) {
        assertEquals(node("rest").boundsInRoot.size, node("on").boundsInRoot.size, "a selected tab is as large as the others")
        assertEquals(node("compact-rest").boundsInRoot.size, node("compact-on").boundsInRoot.size, "and a compact one")
        // The words are as wide selected as not: one weight.
        assertEquals(textWidth(node("rest")), textWidth(node("on")))
    }

    @Test
    fun ty04_aSwitchRowIsTheSameOnAndOff() = component(width = 600, height = 300, content = {
        Column(Modifier.padding(10.dp)) {
            Box(Modifier.testTag("off").width(400.dp)) { SwitchRow("Haptics", "Felt on touch screens.", false, Modifier) {} }
            Box(Modifier.testTag("on").width(400.dp)) { SwitchRow("Haptics", "Felt on touch screens.", true, Modifier) {} }
        }
    }) {
        assertEquals(node("off").boundsInRoot.size, node("on").boundsInRoot.size)
        assertEquals(textWidth(node("off")), textWidth(node("on")))
    }

    private fun DesktopComposeUiTest.texts(inside: SemanticsNode): List<Pair<String, Rect>> =
        onAllNodes(SemanticsMatcher("text") { it.config.contains(SemanticsProperties.Text) }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { it.boundsInRoot.isEmpty.not() && inside.boundsInRoot.contains(it.boundsInRoot.center) }
            .map { (it.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { t -> t.text } ?: "") to it.boundsInRoot }

    private fun DesktopComposeUiTest.textWidth(inside: SemanticsNode): List<Float> = texts(inside).map { it.second.width }

    // ---- TY-09: a small tag beside a line adds nothing to the line ---------------------------------------------

    @Test
    fun ty09_aTagBesideBodyTextAddsNoHeightToItsLine() = component(width = 500, height = 200, content = {
        Column(Modifier.padding(10.dp)) {
            Row(Modifier.testTag("plain"), verticalAlignment = Alignment.CenterVertically) { Text("Dune", style = LocalTypography.current.body) }
            Row(Modifier.testTag("tagged"), verticalAlignment = Alignment.CenterVertically) { Text("Dune", style = LocalTypography.current.body); Chip("4K") }
            Row(Modifier.testTag("tagged-badge"), verticalAlignment = Alignment.CenterVertically) { Text("Dune", style = LocalTypography.current.body); Chip("Watched", emphasized = true, icon = Icon.CHECK) }
        }
    }) {
        val line = node("plain").boundsInRoot.height
        assertTrue(abs(node("tagged").boundsInRoot.height - line) < 1f, "a tag: ${node("tagged").boundsInRoot.height} against a line of $line")
        assertTrue(abs(node("tagged-badge").boundsInRoot.height - line) < 1f, "a badge: ${node("tagged-badge").boundsInRoot.height} against a line of $line")
        // Why: the tag's own line is tighter than the body's, so it can be taller in letters and not in room.
        assertTrue(TypeScale.utility.lineHeight < TypeScale.body.lineHeight)
    }

    // ---- TY-17: stacked text is spaced by the smaller text ------------------------------------------------------

    /** The gap between a title and the description under it, against the line the description is set in. */
    private fun DesktopComposeUiTest.stackedGap(inside: SemanticsNode): Pair<Float, Float> {
        // The title and its description share a left edge; the value beside a stepper's arrows does not.
        val all = texts(inside)
        val left = all.minOf { it.second.left }
        val lines = all.filter { abs(it.second.left - left) < 2f }.sortedBy { it.second.top }
        assertTrue(lines.size >= 2, "a title and a description: ${lines.map { it.first }}")
        val smaller = lines.minBy { it.second.height }.second.height
        return (lines[1].second.top - lines[0].second.bottom) to smaller
    }

    @Test
    fun ty17_aDescriptionStandsCloserToItsTitleThanTheHeightOfItsOwnLine() = component(width = 700, height = 500, content = {
        Column(Modifier.padding(10.dp)) {
            Box(Modifier.testTag("switch").width(500.dp)) { SwitchRow("Haptics", "Felt on touch screens.", true, Modifier) {} }
            Box(Modifier.testTag("option").width(500.dp)) { Option(Icon.FOLDER, "A folder on this device", "Movies and shows stored here.", Modifier) {} }
            Box(Modifier.testTag("stepper").width(500.dp)) { StepRow("Interface size", "How large everything is drawn.", "100%", 3, {}, {}) }
        }
    }) {
        for (tag in listOf("switch", "option", "stepper")) {
            val (gap, smaller) = stackedGap(node(tag))
            println("TY-17 $tag: gap ${"%.1f".format(gap)} px under a line of ${"%.1f".format(smaller)} px")
            assertTrue(gap >= 0f && gap <= smaller * 0.5f, "$tag: the gap of $gap is within half of the smaller line, $smaller")
        }
    }

    // ---- SP-01: more horizontal padding than vertical -----------------------------------------------------------

    private fun DesktopComposeUiTest.insets(box: SemanticsNode): Pair<Float, Float> {
        val text = texts(box).first().second
        val frame = box.boundsInRoot
        return (text.left - frame.left) to (text.top - frame.top)
    }

    @Test
    fun sp01_everyControlWithWordsHasMoreRoomAtItsSidesThanAtItsTop() = component(width = 800, height = 600, content = {
        Column(Modifier.padding(10.dp)) {
            for (style in ButtonStyle.entries) Box(Modifier.testTag("button-$style")) { Button("Add media", {}, style = style) }
            Box(Modifier.testTag("tab")) { Tab("Season 1", false, onClick = {}) }
            Box(Modifier.testTag("tab-compact")) { Tab("Versions", false, compact = true, onClick = {}) }
            Box(Modifier.testTag("chip")) { Chip("4K") }
            Box(Modifier.testTag("choice")) { dev.reflux.ui.components.ChoiceChip("Unwatched", false, onClick = {}) }
            Box(Modifier.testTag("field").width(300.dp)) { dev.reflux.ui.components.TextInput("Attic", {}, "Name") }
        }
    }) {
        val wanted = ButtonStyle.entries.map { "button-$it" } + listOf("tab", "tab-compact", "chip", "choice")
        for (tag in wanted) {
            val (side, top) = insets(node(tag))
            println("SP-01 $tag: sides ${"%.1f".format(side)} px, top ${"%.1f".format(top)} px")
            assertTrue(side > top, "$tag: $side at the sides, $top above")
        }
    }

    // ---- SP-02, SP-07: space above a heading and proximity, on the real pages -----------------------------------

    private class Seen(val text: String, val bounds: Rect, val heading: Boolean)

    private fun DesktopComposeUiTest.seen(): List<Seen> =
        onAllNodes(SemanticsMatcher("text") { it.config.contains(SemanticsProperties.Text) }, useUnmergedTree = true).fetchSemanticsNodes()
            .filter { !it.boundsInRoot.isEmpty && it.config.getOrNull(SemanticsProperties.Text)?.joinToString("") { t -> t.text }?.isNotBlank() == true }
            .map { Seen(it.config.getOrNull(SemanticsProperties.Text)!!.joinToString("") { t -> t.text }, it.boundsInRoot, it.config.contains(SemanticsProperties.Heading) || it.parent?.config?.contains(SemanticsProperties.Heading) == true) }

    /** What a person sees as a thing on a page: a control or a line of text, as its own box (a row's plate included), not what holds them. */
    private fun DesktopComposeUiTest.boxes(): List<Rect> =
        onAllNodes(SemanticsMatcher("a box") { it.config.contains(SemanticsActions.OnClick) || it.config.contains(SemanticsProperties.Text) }).fetchSemanticsNodes()
            .filter { !it.boundsInRoot.isEmpty && it.boundsInRoot.height < 400f }.map { it.boundsInRoot }

    /** What lies above and below [of] in its column: the nearest text that overlaps it sideways. */
    private fun neighbours(all: List<Seen>, of: Seen): Pair<Seen?, Seen?> {
        val column = all.filter { it !== of && it.bounds.left < of.bounds.right && it.bounds.right > of.bounds.left }
        return column.filter { it.bounds.bottom <= of.bounds.top + 1f }.maxByOrNull { it.bounds.bottom } to column.filter { it.bounds.top >= of.bounds.bottom - 1f }.minByOrNull { it.bounds.top }
    }

    @Test
    fun sp02_thereIsMoreSpaceAboveAHeadingThanBelowIt() {
        val failures = mutableListOf<String>()
        var measured = 0
        for (size in listOf(ReviewSize.PHONE, ReviewSize.DESKTOP, ReviewSize.TELEVISION)) {
            val world = DownloadsWorld()
            screen(world.world, if (size.television) world.tvPlatform() else world.platform, width = size.width, height = size.height, density = size.density) { app ->
                with(world) { begin(app) }
                kotlinx.coroutines.runBlocking { with(world.offline) { enqueue(planFor(listOf(world.ronin))) } }
                for ((destination, words) in listOf(Destination.Settings to "Search settings", Destination.Sources to "Add media", Destination.Downloads to "Ronin", Destination.Profiles to "Watching now")) {
                    runOnIdle { app.go(destination) }
                    awaitText(words)
                    mainClock.advanceTimeBy(1_500)
                    waitForIdle()
                    val all = seen()
                    val boxes = boxes()
                    for (heading in all.filter { it.heading }) {
                        // Against what is drawn around it: a row's plate counts from its edge, not from its first word.
                        val column = boxes.filter { it.left < heading.bounds.right && it.right > heading.bounds.left && !it.contains(heading.bounds.center) }
                        val above = column.filter { it.bottom <= heading.bounds.top + 1f }.maxByOrNull { it.bottom } ?: continue
                        val below = column.filter { it.top >= heading.bounds.bottom - 1f }.minByOrNull { it.top } ?: continue
                        val before = heading.bounds.top - above.bottom
                        val after = below.top - heading.bounds.bottom
                        measured++
                        println("SP-02 $destination at $size: \"${heading.text}\" ${"%.1f".format(before)} above, ${"%.1f".format(after)} below")
                        if (before < after) failures += "$destination at $size: \"${heading.text}\" has $before above and $after below"
                    }
                }
            }
        }
        assertTrue(measured >= 6, "headings were measured: $measured")
        assertEquals(emptyList(), failures)
    }

    @Test
    fun sp07_aRowsOwnLinesAreCloserToEachOtherThanToTheNextRow() {
        val world = DownloadsWorld()
        screen(world.world, world.platform, width = 1440, height = 900) { app ->
            with(world) { begin(app) }
            var pairs = 0
            val failures = mutableListOf<String>()
            for ((destination, words) in listOf(Destination.Settings to "Search settings", Destination.Profiles to "Watching now", Destination.Sources to "Add media")) {
            runOnIdle { app.go(destination) }
            awaitText(words)
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            val all = seen().sortedBy { it.bounds.top }
            // A row's title and the line under it, against that line and the next row's title.
            for (title in all.filter { !it.heading }) {
                val (_, below) = neighbours(all, title)
                val line = below ?: continue
                if (line.heading || title.bounds.height > 26f || line.bounds.height >= title.bounds.height || line.bounds.left > title.bounds.left + 4f) continue
                val (_, next) = neighbours(all, line)
                val following = next ?: continue
                val inner = line.bounds.top - title.bounds.bottom
                val between = following.bounds.top - line.bounds.bottom
                pairs++
                if (inner >= between) failures += "\"${title.text}\" and \"${line.text}\" are $inner apart, and $between from \"${following.text}\""
            }
            }
            println("SP-07: $pairs pairs of a title and its line")
            assertTrue(pairs >= 4, "pairs were measured: $pairs")
            assertEquals(emptyList(), failures)
        }
    }

    // ---- SP-06: not everything goes in a card -------------------------------------------------------------------

    private fun PixelMap.platesShare(ground: Color): Float {
        var plates = 0
        var all = 0
        fun level(c: Color) = maxOf(abs(c.red - ground.red), abs(c.green - ground.green), abs(c.blue - ground.blue)) * 255
        for (y in 0 until height step 3) for (x in 0 until width step 3) {
            all++
            // A plate is a lifted surface: a little off the ground, a long way short of text or artwork.
            val off = level(this[x, y])
            if (off in 2f..30f) plates++
        }
        return plates.toFloat() / all
    }

    @Test
    fun sp06_aPageIsNotMostlyCards() {
        val world = DownloadsWorld()
        val shares = linkedMapOf<String, Float>()
        screen(world.world, world.platform, width = 1440, height = 900) { app ->
            with(world) { begin(app) }
            kotlinx.coroutines.runBlocking { with(world.offline) { enqueue(planFor(listOf(world.ronin))) } }
            for ((name, destination, words) in listOf(
                Triple("downloads", Destination.Downloads, "Ronin"), Triple("sources", Destination.Sources, "Add media"), Triple("profiles", Destination.Profiles, "Watching now"),
                Triple("settings", Destination.Settings, "Search settings"), Triple("about", Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT), "Privacy"),
            )) {
                runOnIdle { if (destination is Destination.Section) app.go(destination) else app.navigator.open(destination) }
                awaitText(words)
                mainClock.advanceTimeBy(1_500)
                waitForIdle()
                shares[name] = captureToImage().toPixelMap().platesShare(RefluxColors.background)
            }
        }
        println("SP-06 share of each page drawn on a plate: $shares")
        for ((name, share) in shares) assertTrue(share < 0.4f, "$name: ${"%.0f".format(share * 100)} % of the page is on cards")
    }

    // ---- A fault the review found: at the largest text a source's card cut its own description ---------------------

    private fun DesktopComposeUiTest.overflowing(headingsOnly: Boolean = false): List<String> =
        onAllNodes(SemanticsMatcher("text") { it.config.contains(SemanticsActions.GetTextLayoutResult) }, useUnmergedTree = true).fetchSemanticsNodes().filter { !headingsOnly || it.config.contains(SemanticsProperties.Heading) || it.parent?.config?.contains(SemanticsProperties.Heading) == true }.mapNotNull { node ->
            val results = mutableListOf<TextLayoutResult>()
            node.config.getOrNull(SemanticsActions.GetTextLayoutResult)?.action?.invoke(results)
            results.singleOrNull()?.takeIf { it.layoutInput.text.text.isNotEmpty() && (it.hasVisualOverflow || it.multiParagraph.maxIntrinsicWidth > it.size.width + 1f && it.layoutInput.maxLines == 1) }?.layoutInput?.text?.text
        }

    @Test
    fun aSourcesCardSaysWhatItHoldsWholeAtTheLargestText() {
        val world = DownloadsWorld()
        screen(world.world, world.platform, width = 360, height = 780, fontScale = 2f) { app ->
            with(world) { begin(app) }
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch); app.go(Destination.Sources) }
            awaitText("Add media")
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            val cut = overflowing().filter { it.startsWith("Folder") }
            assertEquals(emptyList(), cut, "a source's kind, state and share of the library are whole")
        }
    }

    @Test
    fun aFolderPageNamesItselfWholeAtTheLargestTextOnAPhone() {
        val world = DownloadsWorld()
        screen(world.world, world.platform, width = 360, height = 780, fontScale = 2f) { app ->
            with(world) { begin(app) }
            runOnIdle { app.onSignal(dev.reflux.core.input.InputSignal.Touch); app.navigator.open(Destination.SourceLibrary(world.world.source.descriptor.id, folder = "Breaking Bad")) }
            awaitText("Pin")
            mainClock.advanceTimeBy(1_500)
            waitForIdle()
            assertEquals(emptyList(), overflowing(headingsOnly = true).filter { it.startsWith("Breaking") }, "the page's name is whole")
        }
    }
}
