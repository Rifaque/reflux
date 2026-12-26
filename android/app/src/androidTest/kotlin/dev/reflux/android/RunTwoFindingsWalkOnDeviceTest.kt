package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.os.SystemClock
import android.view.InputDevice
import android.view.KeyCharacterMap
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import java.util.Collections
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class RunTwoFindingsWalkOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val television get() = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private var activity: Activity? = null
    private lateinit var app: AppState
    private val shots get() = File(context.filesDir, "walks").also { it.mkdirs() }
    private val model = android.os.Build.MODEL.replace(' ', '_')

    @Before
    fun setUp() {
        directory = File(context.filesDir, "walk-run2-${System.nanoTime()}").also { it.mkdirs() }
        val red = { path: String ->
            File(directory, path).also { it.parentFile.mkdirs() }.outputStream().use { out -> instrumentation.context.assets.open("red.mp4").use { it.copyTo(out) } }
        }
        FILMS.forEachIndexed { i, title -> red("$title (${2001 + i})/${title.replace(' ', '.')}.${2001 + i}.mp4") }
        // Twelve episodes, so that the page is longer than a portrait tablet's screen.
        (1..12).forEach { red("Lantern Hill/Season 1/Lantern.Hill.S01E${"%02d".format(it)}.mkv") }
        folder = DocumentTreeSource(FolderTree(directory), "test://walk-run2", "Walk run two")
        environment.library.addSource(folder, "test://walk-run2")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
    }

    @After
    fun tearDown() {
        runCatching { instrumentation.runOnMainSync { activity?.finish() } }
        runCatching { environment.library.removeSource(folder.descriptor.id) }
        directory.deleteRecursively()
    }

    private fun start() {
        val started = instrumentation.startActivitySync(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        activity = started
        app = MainActivity::class.java.getDeclaredField("app").apply { isAccessible = true }.get(started) as AppState
        until("Home") { app.navigator.current == Destination.Home && app.profileGate == null }
        Thread.sleep(1500)
    }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    private fun nodes(): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            out += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        instrumentation.uiAutomation.forgetTree()
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    private fun AccessibilityNodeInfo.words() = (text ?: contentDescription)?.toString().orEmpty()
    private fun AccessibilityNodeInfo.bounds() = Rect().also(::getBoundsInScreen)

    private fun dump(name: String) {
        val text = nodes().joinToString("\n") { n ->
            "${n.className} | ${n.words()} | ${n.bounds().flattenToString()} | focused=${n.isFocused} focusable=${n.isFocusable} clickable=${n.isClickable} sel=${n.isSelected} head=${n.isHeading} vis=${n.isVisibleToUser} pane=${n.paneTitle} id=${n.viewIdResourceName}"
        }
        File(shots, "dump-$model-$orientation-$name.txt").writeText(text)
    }

    private val orientation get() = if (context.resources.displayMetrics.let { it.widthPixels > it.heightPixels }) "land" else "port"

    private fun shot(name: String) {
        val bitmap: Bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(shots, "run2-$model-$orientation-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun key(code: Int, settle: Long = 450) {
        val t = SystemClock.uptimeMillis()
        for (action in intArrayOf(KeyEvent.ACTION_DOWN, KeyEvent.ACTION_UP)) {
            val e = KeyEvent(t, SystemClock.uptimeMillis(), action, code, 0, 0, KeyCharacterMap.VIRTUAL_KEYBOARD, 0, 0, InputDevice.SOURCE_KEYBOARD)
            instrumentation.uiAutomation.injectInputEvent(e, true)
        }
        Thread.sleep(settle)
    }

    private val log = StringBuilder()
    private val findings = mutableListOf<String>()

    private fun note(line: String) {
        log.appendLine(line)
        android.util.Log.i("RunTwoWalk", line)
        File(shots, "run2-$model-$orientation-notes.txt").appendText(line + "\n")
    }

    // Input and focus --------------------------------------------------------------------------------------------

    /**
     * The node that holds focus, read from a fresh walk of the accessibility tree. The platform's own answer to "where is
     * focus" (`findFocus`) is kept until Compose sends its next batch of events and was seen to be a press behind, so it is
     * not used. The host view, which answers for the whole window while nothing inside has focus, does not count.
     */
    private fun focusNode(): AccessibilityNodeInfo? {
        val window = context.resources.displayMetrics
        return nodes().lastOrNull { it.isFocused && it.isFocusable && it.bounds().let { b -> b.width() < window.widthPixels * 0.95 || b.height() < window.heightPixels * 0.95 } }
    }

    private fun focusBounds(): Rect? = focusNode()?.bounds()

    /**
     * The navigation's own area, whatever its form. A tablet's rail and a desktop's sidebar carry the brand ("Reflux, ..."): the
     * highest ancestor of that mark that holds no page heading. A phone's navigation has no brand: a bottom bar when upright,
     * a compact rail down the side when on its side (RefluxApp.kt, CompactNavigation and NavigationRail). Both expose their
     * destinations as the same kind of node, the bar's or rail's focusable items of one size lined up in a row or a column,
     * of which the one for where the viewer is has `isSelected`. The area is the union of those items.
     */
    private fun railRect(): Rect {
        until("the navigation", 15_000) { nodes().let { all -> all.any { it.words().startsWith("Reflux,") } || navigationItems(all).isNotEmpty() } }
        val all = nodes()
        val headings = all.filter { it.isHeading && it.isVisibleToUser }.map { it.bounds() }
        val brand = all.firstOrNull { it.words().startsWith("Reflux,") }
        if (brand == null) {
            val items = navigationItems(all)
            if (items.isEmpty()) { shot("no-navigation"); dump("no-navigation"); error("no navigation on this layout") }
            return Rect(items.first()).also { r -> items.forEach { r.union(it) } }
        }
        var rect = brand.bounds()
        var up = brand.parent
        while (up != null) {
            val b = up.bounds()
            if (headings.any { b.contains(it.centerX(), it.centerY()) }) break
            rect = b
            up = up.parent
        }
        return rect
    }

    /**
     * A phone's navigation destinations: the selected, focusable item and the focusable items of its size that share its row
     * or its column (at least three, so that one selected chip in a page does not pass for a navigation).
     */
    private fun navigationItems(all: List<AccessibilityNodeInfo>): List<Rect> {
        val focusable = all.filter { it.isFocusable && it.isVisibleToUser }.map { it.bounds() }
        for (selected in all.filter { it.isSelected && it.isFocusable && it.isVisibleToUser }.map { it.bounds() }) {
            val row = focusable.filter { it.width() == selected.width() && it.height() == selected.height() && it.top == selected.top }
            val column = focusable.filter { it.width() == selected.width() && it.height() == selected.height() && it.left == selected.left }
            val line = listOf(row, column).maxByOrNull { it.size }!!
            if (line.size >= 3) return line
        }
        return emptyList()
    }

    /** A bottom bar runs along a row (a phone held upright); a rail runs down a column (a tablet, a phone on its side). */
    private fun isBar(rail: Rect) = rail.width() > rail.height()

    /** A television's rail opens over the page while it has focus: its items then begin where the closed rail does and end well beyond it. */
    private fun inRail(rail: Rect, focus: Rect?) = focus != null &&
        (rail.contains(focus.centerX(), focus.centerY()) || !isBar(rail) && focus.left in rail.left until rail.right && focus.centerY() in rail.top..rail.bottom)

    /** A film's card says its title and year; a show's, its title (and, on Home, how many episodes are new). */
    private fun String.isCardOf(title: String) = this == title || startsWith("$title,")

    /** The card for [title] on the page: its described node, not a heading. */
    private fun card(title: String): Rect? = nodes().firstOrNull {
        it.isVisibleToUser && !it.isHeading && it.className == "android.view.View" && it.words().isCardOf(title) && it.bounds().height() > 100
    }?.bounds()

    /** Whether focus holds [title]'s card: the focused node holds the card's description (a focused card is drawn larger, so its bounds are not compared). */
    private fun focusHolds(title: String): Boolean {
        val focus = focusBounds() ?: return false
        return nodes().any { it.isVisibleToUser && !it.isHeading && it.words().isCardOf(title) && focus.contains(it.bounds()) }
    }

    private fun movesToward(title: String, rail: Rect, along: Int = KeyEvent.KEYCODE_DPAD_RIGHT): Int? {
        val target = card(title)
        val focus = focusBounds()
        if (focus != null && target != null && focusHolds(title)) return null
        if (focus == null) return KeyEvent.KEYCODE_DPAD_DOWN
        if (inRail(rail, focus)) return if (isBar(rail)) KeyEvent.KEYCODE_DPAD_UP else KeyEvent.KEYCODE_DPAD_RIGHT
        // Movies and Shows are grids that scroll down; only Home's shelves scroll sideways.
        if (target == null && app.navigator.current != Destination.Home) return KeyEvent.KEYCODE_DPAD_DOWN
        if (target == null) {
            // The card is in a row that scrolls sideways and is not in view yet (a phone shows two cards of a row). The films
            // share a row, and the show has a row of its own beneath them ("TV Shows", seen on the Pad 7 2026-12-19): find the
            // row of the kind looked for, go down to it, then along it. Without any of its cards in view, down the page.
            val kind = if (title == SHOW) listOf(SHOW) else FILMS
            val own = nodes().filter {
                it.isVisibleToUser && !it.isHeading && it.className == "android.view.View" && it.bounds().height() > 100 &&
                    kind.any { t -> it.words().isCardOf(t) }
            }.map { it.bounds() }
            // In a library with shows of its own the one looked for may be well along its row, with none of its kind in view: the row
            // is known by its heading, the nearest above focus, and is searched along (seen on the Nothing Phone (2a), 2026-12-20).
            val heading = nodes().filter { it.isVisibleToUser && it.isHeading && it.bounds().bottom <= focus.top }.maxByOrNull { it.bounds().bottom }?.words()
            if (title == SHOW && own.isEmpty() && heading == "TV Shows") return along
            val row = own.firstOrNull() ?: return KeyEvent.KEYCODE_DPAD_DOWN
            return when {
                focus.centerY() < row.top -> KeyEvent.KEYCODE_DPAD_DOWN
                focus.centerY() > row.bottom -> KeyEvent.KEYCODE_DPAD_UP
                else -> along
            }
        }
        val dy = target.centerY() - focus.centerY()
        val dx = target.centerX() - focus.centerX()
        return if (Math.abs(dy) > target.height() / 2) { if (dy > 0) KeyEvent.KEYCODE_DPAD_DOWN else KeyEvent.KEYCODE_DPAD_UP }
        else if (dx > 0) KeyEvent.KEYCODE_DPAD_RIGHT else KeyEvent.KEYCODE_DPAD_LEFT
    }

    /** Puts focus on [title]'s card by direction keys alone, as a viewer with a keyboard or remote would. */
    private fun focusCard(title: String, rail: Rect) {
        // Along a row that scrolls sideways, the way is not known until the end of the row is met: then it turns round.
        // The show is usually the first card of its row.
        var along = if (title == SHOW) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
        var before: String? = null
        var last = 0
        repeat(90) { step ->
            val here = focusBounds()
            val said = focusNode()?.let { f -> nodes().firstOrNull { it.isVisibleToUser && it.words().isNotEmpty() && f.bounds().contains(it.bounds()) }?.words() }
            if (said != null && said == before && (last == KeyEvent.KEYCODE_DPAD_RIGHT || last == KeyEvent.KEYCODE_DPAD_LEFT)) {
                along = if (last == KeyEvent.KEYCODE_DPAD_RIGHT) KeyEvent.KEYCODE_DPAD_LEFT else KeyEvent.KEYCODE_DPAD_RIGHT
            }
            // Left past the first card of a row beside a rail is the rail, not the end of the row: the rest of the row is to the right.
            if (last == KeyEvent.KEYCODE_DPAD_LEFT && inRail(rail, here)) along = KeyEvent.KEYCODE_DPAD_RIGHT
            val next = movesToward(title, rail, along) ?: return
            if (step % 5 == 0) note("focusCard $title: step $step, key ${KeyEvent.keyCodeToString(next)}, focus $here, card ${card(title)}")
            before = said
            last = next
            key(next, 350)
        }
        throw AssertionError("could not reach the card of $title by direction keys; focus is at ${focusBounds()}")
    }

    /** Goes to the navigation by the direction its form is entered by: Left for a rail at the side, Down for a bar below the page (B-156: never sideways). */
    private fun focusRail(rail: Rect) {
        val toward = if (isBar(rail)) KeyEvent.KEYCODE_DPAD_DOWN else KeyEvent.KEYCODE_DPAD_LEFT
        repeat(if (isBar(rail)) 60 else 12) {
            if (inRail(rail, focusBounds())) return
            key(toward, 350)
        }
        throw AssertionError("could not reach the navigation by ${KeyEvent.keyCodeToString(toward)}; focus is at ${focusBounds()}")
    }

    /** Frames looked at by [sampling], as (ms, how much of a focus ring is drawn around the navigation's current item). */
    private var rings: MutableList<Pair<Long, Double>> = Collections.synchronizedList(mutableListOf())

    /** The navigation's item for where the viewer is: selected, and one of the navigation's focusable nodes. */
    private fun currentRailItem(rail: Rect): Rect = nodes().first { it.isSelected && it.isFocusable && inRail(rail, it.bounds()) }.bounds()

    /**
     * The share of the lines beside [item]'s edges that hold a bright pixel: a focus ring is a bright outline, a selected item
     * is not. For a rail: the rows beside its left and right edges. For a bar: the columns beside its top and bottom edges
     * (a bar's items are side by side, so their left and right edges lie close to a neighbour's).
     */
    private fun ringScore(bitmap: Bitmap, item: Rect, bar: Boolean = false): Double {
        fun bright(x: Int, y: Int) = x in 0 until bitmap.width && y in 0 until bitmap.height && bitmap.getPixel(x, y).let { c ->
            (android.graphics.Color.red(c) + android.graphics.Color.green(c) + android.graphics.Color.blue(c)) / 3 > 215
        }
        if (bar) {
            val columns = (item.left + item.width() / 4)..(item.right - item.width() / 4) step 4
            val hits = columns.count { x -> (item.top - 10..item.top + 6).any { bright(x, it) } && (item.bottom - 6..item.bottom + 10).any { bright(x, it) } }
            return hits.toDouble() / columns.count()
        }
        val rows = (item.top + item.height() / 4)..(item.bottom - item.height() / 4) step 4
        val hits = rows.count { y -> (item.left - 10..item.left + 6).any { bright(it, y) } && (item.right - 6..item.right + 10).any { bright(it, y) } }
        return hits.toDouble() / rows.count()
    }

    private class Sample(val ms: Long, val dest: Destination, val focus: Rect?, val inRail: Boolean)

    /** Samples the destination and where focus is, as fast as the accessibility tree answers, while [act] runs and for [forMs] after it. */
    private fun sampling(rail: Rect, forMs: Long = 1500, item: Rect? = null, act: () -> Unit): List<Sample> {
        rings = Collections.synchronizedList(mutableListOf())
        val out = Collections.synchronizedList(mutableListOf<Sample>())
        val stop = AtomicBoolean(false)
        val t0 = SystemClock.uptimeMillis()
        val sampler = thread {
            while (!stop.get()) {
                val f = runCatching { focusBounds() }.getOrNull()
                out += Sample(SystemClock.uptimeMillis() - t0, app.navigator.current, f, inRail(rail, f))
            }
        }
        // What is drawn, too: the accessibility tree is kept until Compose's next batch of events and can miss a focus ring that
        // is on screen for half a second, so the navigation's current item is also looked at in screenshots.
        val painter = item?.let {
            thread {
                while (!stop.get()) {
                    val bitmap = instrumentation.uiAutomation.takeScreenshot() ?: continue
                    rings += (SystemClock.uptimeMillis() - t0) to ringScore(bitmap, it, isBar(rail))
                }
            }
        }
        act()
        Thread.sleep(forMs)
        stop.set(true)
        sampler.join()
        painter?.join()
        return out.toList()
    }

    private fun goTo(destination: Destination.Section, rail: Rect) {
        instrumentation.runOnMainSync { app.go(destination) }
        until("$destination") { app.navigator.current == destination }
        Thread.sleep(1200)
    }

    private fun idOf(title: String, show: Boolean) =
        (if (show) environment.library.shows() else environment.library.movies()).first { it.item.title == title }.item.id

    /** Whether focus is in an open field, whose name is its button's. */
    private fun inAField() = focusNode()?.let { it.isEditable || it.className == "android.widget.EditText" } == true

    private fun keyModality() {
        val keyed = setOf(dev.reflux.core.input.InputModality.KEYBOARD, dev.reflux.core.input.InputModality.DIRECTIONAL)
        repeat(4) { attempt ->
            key(KeyEvent.KEYCODE_DPAD_DOWN)
            note("keyModality: after press ${attempt + 1} the modality is ${app.input.modality}, focus ${focusBounds()}")
            if (app.input.modality in keyed) return
        }
        assertTrue(app.input.modality in keyed, "the app is in a key modality, was ${app.input.modality}")
    }

    // B-209 ------------------------------------------------------------------------------------------------------

    /** OK on [title]'s card: Details of [show]/[title] is where it goes, the navigation never lights or opens, directions still work there, Back returns to the card. */
    private fun chooseAndReturn(label: String, title: String, show: Boolean, rail: Rect, origin: Destination) {
        focusCard(title, rail)
        assertTrue(focusHolds(title), "$label: focus is on $title's card, at ${focusBounds()}")
        shot("$label-1-focused")
        val item = currentRailItem(rail)
        val resting = instrumentation.uiAutomation.takeScreenshot()!!.let { ringScore(it, item, isBar(rail)) }
        val samples = sampling(rail, item = item) {
            Thread.sleep(150)
            key(KeyEvent.KEYCODE_DPAD_CENTER, 120)
            shot("$label-2-after-ok")
        }
        val expected = idOf(title, show)
        val railSamples = samples.count { it.inRail }
        val onDetails = samples.count { (it.dest as? Destination.Details)?.itemId == expected }
        note("$label: ${samples.size} samples (each a fresh walk of the tree, about ${samples.last().ms / samples.size} ms apart) over ${samples.last().ms} ms; destination Details of $title in $onDetails; focus in the navigation in $railSamples; first Details sample at ${samples.firstOrNull { it.dest is Destination.Details }?.ms} ms")
        assertTrue(samples.size >= 6, "$label: enough samples were taken (${samples.size})")
        assertTrue(app.navigator.current.let { it is Destination.Details && it.itemId == expected }, "$label: Details of $title is the destination, was ${app.navigator.current}")
        val ringed = rings.filter { it.second > resting + 0.6 }
        note("$label: ${rings.size} frames looked at (about ${rings.lastOrNull()?.first?.div(maxOf(1, rings.size))} ms apart); a focus ring on the navigation's ${item} (resting score $resting) in ${ringed.size}: ${ringed.take(8).map { "${it.first} ms" }}")
        // These two are kept and reported at the end, so that the walk goes on to the other cards and the rest of its checks.
        if (ringed.isNotEmpty()) findings += "$label: a focus ring was drawn on the navigation's current item in ${ringed.size} of ${rings.size} frames, from ${ringed.first().first} to ${ringed.last().first} ms"
        // The standard is what the viewer sees (D-89): the system may put focus on the navigation for a moment as the card goes,
        // which is noted above, but the navigation shows no ring and a side navigation stays closed.
        val opened = samples.filter { it.inRail && !isBar(rail) && it.focus!!.right > rail.right + 8 }
        if (opened.isNotEmpty()) findings += "$label: the side navigation opened in ${opened.size} of ${samples.size} samples: ${opened.take(5).map { it.ms to it.focus }}"
        // Details' first control holds focus: the page's main action (Play or Resume), not the Back button or the navigation.
        // A page that is slow to be read (a library being refreshed on a stick) has nothing to focus until it is there: it is waited for, and
        // focus must then be on its main action without a press.
        runCatching { until("Details' main action", 20_000) { nodes().any { n -> n.isVisibleToUser && n.words().let { it.startsWith("Play") || it.startsWith("Resume") } } } }
        Thread.sleep(600)
        shot("$label-2b-details-settled"); dump("$label-details")
        val focus = focusNode()
        assertNotNull(focus, "$label: something on Details holds focus")
        val focusRect = focus.bounds()
        assertTrue(!inRail(rail, focusRect), "$label: focus on Details is not in the navigation: $focusRect")
        val inside = nodes().filter { it.isVisibleToUser && focusRect.contains(it.bounds()) && it.words().isNotEmpty() }.map { it.words() }
        note("$label: Details' focus is $focusRect holding $inside")
        assertTrue(inside.any { it.startsWith("Play") || it.startsWith("Resume") }, "$label: Details' first control (Play or Resume) holds focus, not $inside at $focusRect")
        shot("$label-3-details")
        stillGoes(label, rail)
        key(KeyEvent.KEYCODE_BACK, 900)
        assertEquals(origin, app.navigator.current, "$label: Back returned to $origin")
        Thread.sleep(500)
        // The returning page scrolls the card back into view and the card settles from the larger size of a focused card: give it a moment.
        runCatching { until("focus on $title's card", 3_000) { focusHolds(title) } }
        shot("$label-4-back"); dump("$label-back")
        val said = focusNode()?.let { f -> nodes().filter { it.isVisibleToUser && it.words().isNotEmpty() && f.bounds().contains(it.bounds()) }.map { it.words() } }
        note("$label: after Back focus is ${focusBounds()} holding $said")
        // Kept and reported at the end, like the two above, so that the walk goes on to the other pages.
        if (!focusHolds(title)) findings += "$label: after Back focus is not on $title's card: ${focusBounds()} holding $said"
    }

    /** Directions still move focus on the page that arrived, never losing it, and a side navigation is gone into and left again (D-89). */
    private fun stillGoes(label: String, rail: Rect) {
        for (direction in listOf(KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_UP)) {
            key(direction, 500)
            assertNotNull(focusBounds(), "$label: focus is somewhere after ${KeyEvent.keyCodeToString(direction)}")
        }
        if (isBar(rail)) return
        focusRail(rail)
        key(KeyEvent.KEYCODE_DPAD_RIGHT, 700)
        val back = focusBounds()
        assertNotNull(back, "$label: focus is somewhere after leaving the navigation")
        assertTrue(!inRail(rail, back), "$label: Right leaves the navigation for the page, focus at $back")
        note("$label: into the navigation and back to the page, focus at $back")
    }

    @Test
    fun choosingACardOpensItsDetailsAndTheNavigationStaysShut() {
        start()
        val rail = railRect()
        note("navigation area $rail, ${orientation}")
        keyModality()
        chooseAndReturn("b209-home-film", FILMS[0], false, rail, Destination.Home)
        chooseAndReturn("b209-home-show", SHOW, true, rail, Destination.Home)
        goTo(Destination.Movies, rail)
        keyModality()
        chooseAndReturn("b209-movies-film", FILMS[4], false, rail, Destination.Movies)
        goTo(Destination.Shows, rail)
        keyModality()
        chooseAndReturn("b209-shows-show", SHOW, true, rail, Destination.Shows)
        findings.forEach { note("FINDING $it") }
        assertTrue(findings.isEmpty(), "the walk found (the navigation lit or opened while a chosen card's page was arriving, or focus did not return to the card):\n" + findings.joinToString("\n"))
    }

    // B-288 ------------------------------------------------------------------------------------------------------

    /** The words of the card that holds focus. */
    private fun focusedCard(): String? {
        val focus = focusBounds() ?: return null
        return nodes().filter { it.isVisibleToUser && !it.isHeading && it.words().isNotEmpty() && focus.contains(it.bounds()) }.maxByOrNull { it.bounds().height() }?.words()
    }

    /** Fifteen cards along each of three rows on Home, a title opened, and Back: the card that was opened has the focus, in the same place. */
    @Test
    fun backFromFarAlongARowReturnsToTheCard() {
        val more = (1..24).map { "Far Film $it" } to (1..24).map { "Far Show $it" }
        more.first.forEach { File(directory, "$it (2003)").apply { mkdirs() }.resolve("$it (2003).mkv").writeBytes(ByteArray(8)) }
        more.second.forEach { File(directory, "$it/Season 01").apply { mkdirs() }.resolve("$it S01E01.mkv").writeBytes(ByteArray(8)) }
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
        start()
        keyModality()
        // One device throughout: arrows are a keyboard's away from a television, and OK is a remote's, for which every card is larger.
        val open = if (television) KeyEvent.KEYCODE_DPAD_CENTER else KeyEvent.KEYCODE_ENTER
        val wrong = mutableListOf<String>()
        var rows = 0
        for (row in 1..12) {
            if (rows == 3) break
            // To the row's far end or fifteen along, whichever comes first; a row too short for that is passed.
            var said = focusedCard()
            var along = 0
            while (along < 15) {
                key(KeyEvent.KEYCODE_DPAD_RIGHT, 300)
                val now = focusedCard()
                if (now == null || now == said) break
                said = now
                along++
            }
            if (along == 15) {
                rows++
                repeat(ROUNDS) { round ->
                    Thread.sleep(700)
                    val card = focusedCard()
                    val place = focusBounds()
                    key(open, 1_800)
                    assertTrue(app.navigator.current is Destination.Details, "$card opened, was ${app.navigator.current}")
                    key(KeyEvent.KEYCODE_BACK, 2_000)
                    assertEquals(Destination.Home, app.navigator.current)
                    val back = focusedCard()
                    note("b288: row $row round $round: opened $card at $place, came back to $back at ${focusBounds()}")
                    if (back != card) wrong += "row $row round $round: opened $card, came back to $back"
                    else focusBounds().let { if (it == null || place == null || kotlin.math.abs(it.left - place.left) > 8) wrong += "row $row round $round: $card came back at $it, was at $place" }
                }
            }
            key(KeyEvent.KEYCODE_DPAD_DOWN, 700)
        }
        assertEquals(3, rows, "three rows long enough to go fifteen cards along")
        assertTrue(wrong.isEmpty(), wrong.joinToString("\n"))
    }

    /** B-283: OK on a show's card in Shows opens the show, fifty times of fifty, with the presses at different moments after focus arrives. */
    @Test
    fun okOnAShowsCardOpensItEveryTime() {
        start()
        keyModality()
        val rail = railRect()
        goTo(Destination.Shows, rail)
        // In a large library its card is below the screen, and focus goes down to it.
        until("the shows") { focusedCard() != null || nodes().any { it.words().isCardOf(SHOW) } }
        focusCard(SHOW, rail)
        val expected = idOf(SHOW, show = true)
        val lost = mutableListOf<String>()
        repeat(PRESSES) { round ->
            until("focus on the card, round $round", 5_000) { focusHolds(SHOW) }
            // From at once to half a second after focus is back on the card.
            Thread.sleep(round % 6 * 100L)
            key(KeyEvent.KEYCODE_DPAD_CENTER, 0)
            val opened = runCatching { until("Details", 3_000) { (app.navigator.current as? Destination.Details)?.itemId == expected } }.isSuccess
            if (!opened) lost += "round $round: ${app.navigator.current}, focus on ${focusedCard()}"
            if (app.navigator.current is Destination.Details) key(KeyEvent.KEYCODE_BACK, 0)
            until("Shows", 5_000) { app.navigator.current == Destination.Shows }
        }
        note("b283: ${PRESSES - lost.size} of $PRESSES opened; $lost")
        assertTrue(lost.isEmpty(), lost.joinToString("\n"))
    }

    /** B-289: asked whether to remove a source, focus is on Keep; and on Remove again once the source is kept. */
    @Test
    fun askingToRemoveASourcePutsFocusOnKeep() {
        start()
        keyModality()
        instrumentation.runOnMainSync { app.navigator.open(Destination.Sources) }
        val name = folder.descriptor.displayName
        fun press(what: String, words: (String) -> Boolean) {
            until("$what in sight") { nodes().any { it.isVisibleToUser && words(it.words()) } }
            val at = nodes().first { it.isVisibleToUser && words(it.words()) }
            // Focus belongs to the control the words are in.
            var control: AccessibilityNodeInfo? = at
            while (control != null && !control.isFocusable) control = control.parent
            control!!.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
            Thread.sleep(400)
            key(KeyEvent.KEYCODE_DPAD_CENTER, 200)
        }
        fun focused(): String = focusBounds()?.let { on -> nodes().filter { it.isVisibleToUser && it.words().isNotEmpty() && on.contains(it.bounds()) }.joinToString(" ") { it.words() } }.orEmpty()
        press("the source") { it == name }
        Thread.sleep(1_000)
        val wrong = mutableListOf<String>()
        // Beneath the screen where there are several sources: gone down to, as a person does.
        pressUntilOn("Open", KeyEvent.KEYCODE_DPAD_DOWN)
        // Along the actions; on an upright phone Remove is on a second line, beneath.
        for (step in 1..14) {
            val on = focusedWords()
            if (on.startsWith("Remove")) break
            key(KeyEvent.KEYCODE_DPAD_RIGHT, 500)
            if (focusedWords() == on) key(KeyEvent.KEYCODE_DPAD_DOWN, 500)
        }
        assertTrue(focusedWords().startsWith("Remove"), "Remove is reached; focus is on \"${focusedWords()}\"")
        key(KeyEvent.KEYCODE_DPAD_CENTER, 200)
        repeat(ASKED) { round ->
            Thread.sleep(1_500)
            focused().let { if ("Keep" !in it) wrong += "asked, round $round: focus on '$it'" }
            if (round == 0) shot("b289-asked")
            key(KeyEvent.KEYCODE_DPAD_CENTER, 1_500)
            focused().let { if (!it.startsWith("Remove")) wrong += "kept, round $round: focus on '$it'" }
            if (wrong.isNotEmpty()) return@repeat
            if (round < ASKED - 1) key(KeyEvent.KEYCODE_DPAD_CENTER, 200)
        }
        note("b289: $ASKED rounds, wrong: $wrong")
        assertTrue(wrong.isEmpty(), wrong.joinToString("\n"))
        assertTrue(environment.library.sources().any { it.id == folder.descriptor.id }, "nothing was removed")
    }

    // Beta 5's pages ----------------------------------------------------------------------------------------------

    /** What the control with focus says, its own words and those in it. */
    private fun focusedWords(): String =
        focusBounds()?.let { on -> nodes().filter { it.isVisibleToUser && it.words().isNotEmpty() && on.contains(it.bounds()) }.joinToString(" ") { it.words() } }.orEmpty()

    /** Presses [code] until what has focus starts with [words]; how often it took. */
    private fun pressUntilOn(words: String, code: Int, atMost: Int = 14): Int {
        repeat(atMost) { if (focusedWords().startsWith(words)) return it else key(code, 500) }
        if (focusedWords().startsWith(words)) return atMost
        throw AssertionError("${KeyEvent.keyCodeToString(code)} never came to \"$words\"; focus is on \"${focusedWords()}\"")
    }

    /** Pins [scope] as its own button does; the application keeps that to itself. */
    private fun pin(scope: dev.reflux.library.LibraryScope.OfSource, pinned: Boolean) {
        AppState::class.java.declaredMethods.first { it.name.startsWith("setPinned") && it.parameterCount == 3 }.apply { isAccessible = true }.invoke(app, scope, pinned, false)
    }

    /** Every category of Settings is opened and left with a remote alone, and Back comes to the row it was opened from. */
    @Test
    fun aRemoteOpensAndLeavesEveryCategoryOfSettings() {
        start()
        val rail = railRect()
        keyModality()
        goTo(Destination.Settings, rail)
        // A remote's page starts on its first row by itself (B-293); a keyboard's first arrow goes to it.
        if (app.input.modality == dev.reflux.core.input.InputModality.DIRECTIONAL) until("Settings to start on its first category") { focusedWords().startsWith("Appearance") }
        pressUntilOn("Appearance", KeyEvent.KEYCODE_DPAD_DOWN, 4)
        shot("b5-settings")
        // The rows there are, read on the way down, since the page shows only some of them at a time; then up to the first again.
        val rows = linkedSetOf<String>()
        repeat(12) { rows += focusedWords(); key(KeyEvent.KEYCODE_DPAD_DOWN, 350) }
        val categories = dev.reflux.ui.state.SettingsCategory.entries.filter { category -> rows.any { it.startsWith(category.title) } }
        assertTrue(categories.size >= 6, "the categories are there: $rows")
        pressUntilOn(categories.first().title, KeyEvent.KEYCODE_DPAD_UP)
        for (category in categories) {
            pressUntilOn(category.title, KeyEvent.KEYCODE_DPAD_DOWN)
            key(KeyEvent.KEYCODE_DPAD_CENTER, 1_200)
            assertEquals(Destination.SettingsPage(category), app.navigator.current, "OK opens ${category.title}")
            assertTrue(focusNode() != null && !inRail(rail, focusBounds()), "${category.title}: focus is on its page, on \"${focusedWords()}\"")
            shot("b5-settings-${category.name.lowercase()}")
            // To the page's end and up again: nothing on it holds the remote.
            // On an upright phone the bar is right beneath: past the end Down goes there, and Back would leave focus on it.
            repeat(12) { if (!inRail(rail, focusBounds())) key(KeyEvent.KEYCODE_DPAD_DOWN, 180) }
            if (inRail(rail, focusBounds())) key(KeyEvent.KEYCODE_DPAD_UP, 500)
            assertTrue(focusNode() != null && !inRail(rail, focusBounds()), "${category.title}: Up comes back into the page; focus is on \"${focusedWords()}\"")
            note("b5: ${category.title}: the last stop is \"${focusedWords()}\"")
            assertEquals(Destination.SettingsPage(category), app.navigator.current, "Down leaves nothing")
            key(KeyEvent.KEYCODE_BACK, 1_000)
            assertEquals(Destination.Settings, app.navigator.current, "Back from ${category.title}")
            assertTrue(focusedWords().startsWith(category.title), "Back comes to ${category.title}'s row; focus is on \"${focusedWords()}\"")
        }
    }

    /**
     * B-304: Settings, Downloads is read before it is drawn; however long that takes, focus is on the page and not left in the
     * navigation. Opened as a viewer going through Settings comes to it, from the category before it; `-e times` says how often.
     */
    @Test
    fun aRemoteOpensDownloadsSettingsAgainAndAgain() {
        val times = InstrumentationRegistry.getArguments().getString("times")?.toInt() ?: 5
        val downloads = dev.reflux.ui.state.SettingsCategory.DOWNLOADS
        val inPage = AppState::class.java.declaredMethods.first { it.name.startsWith("getFocusInPageForTest") }.apply { isAccessible = true }
        @Suppress("UNCHECKED_CAST")
        fun isInPage(): Boolean = (inPage.invoke(app) as? () -> Boolean)?.invoke() == true
        start()
        val rail = railRect()
        keyModality()
        val missed = mutableListOf<Int>()
        repeat(times) { at ->
            goTo(Destination.Settings, rail)
            if (inRail(rail, focusBounds())) key(KeyEvent.KEYCODE_DPAD_RIGHT, 500)
            repeat(12) { if (!focusedWords().startsWith("Appearance")) key(KeyEvent.KEYCODE_DPAD_UP, 200) }
            pressUntilOn("Subtitles", KeyEvent.KEYCODE_DPAD_DOWN)
            key(KeyEvent.KEYCODE_DPAD_CENTER, 1_200)
            shot("b304-subtitles")
            repeat(12) { if (!inRail(rail, focusBounds())) key(KeyEvent.KEYCODE_DPAD_DOWN, 180) }
            if (inRail(rail, focusBounds())) key(KeyEvent.KEYCODE_DPAD_UP, 500)
            key(KeyEvent.KEYCODE_BACK, 1_000)
            pressUntilOn("Downloads", KeyEvent.KEYCODE_DPAD_DOWN)
            // How long until focus is on the page to stay: the last moment it was not.
            key(KeyEvent.KEYCODE_DPAD_CENTER, 0)
            val began = SystemClock.uptimeMillis()
            var lastOut = 0L
            while (SystemClock.uptimeMillis() - began < 1_500) {
                if (app.navigator.current != Destination.SettingsPage(downloads) || !isInPage()) lastOut = SystemClock.uptimeMillis() - began
                Thread.sleep(8)
            }
            assertEquals(Destination.SettingsPage(downloads), app.navigator.current, "OK opens Downloads")
            val there = focusNode() != null && !inRail(rail, focusBounds())
            note("b304: ${at + 1}: in the page $there, after $lastOut ms, on \"${focusedWords().take(40)}\"")
            if (!there) { missed += at + 1; if (missed.size == 1) shot("b304-missed") }
        }
        assertTrue(missed.isEmpty(), "focus was not on the page in ${missed.size} of $times: $missed")
    }

    /** Downloads and the find field, each reached and left with a remote alone. */
    @Test
    fun aRemoteReachesDownloadsAndTheFindField() {
        start()
        val rail = railRect()
        keyModality()
        goTo(Destination.Downloads, rail)
        shot("b5-downloads")
        key(KeyEvent.KEYCODE_DPAD_DOWN, 600)
        assertTrue(focusNode() != null, "Downloads has a place for focus")
        note("b5: Downloads: focus on \"${focusedWords()}\"")

        goTo(Destination.Movies, rail)
        focusCard(FILMS[0], rail)
        repeat(4) { if (!focusedWords().startsWith("Sort") && !focusedWords().startsWith("Filter") && !focusedWords().startsWith("Find on this page")) key(KeyEvent.KEYCODE_DPAD_UP, 500) }
        pressUntilOn("Find on this page", KeyEvent.KEYCODE_DPAD_RIGHT, 6)
        shot("b5-toolbar")
        key(KeyEvent.KEYCODE_DPAD_CENTER, 1_200)
        shot("b5-find-open")
        repeat(3) { if (app.navigator.current == Destination.Movies && (!focusedWords().startsWith("Find on this page") || inAField())) key(KeyEvent.KEYCODE_BACK, 900) }
        assertEquals(Destination.Movies, app.navigator.current, "Back closes the field, not the page")
        assertTrue(focusedWords().startsWith("Find on this page"), "focus is on the magnifier again; it is on \"${focusedWords()}\"")
    }

    /** A pinned place's own menu, from its row in the navigation. */
    @Test
    fun aRemoteOpensAPinnedPlacesMenu() {
        val scope = dev.reflux.library.LibraryScope.OfSource(folder.descriptor.id)
        start()
        val rail = railRect()
        org.junit.Assume.assumeFalse("an upright phone's bar has no rows of pinned places", isBar(rail))
        keyModality()
        goTo(Destination.Movies, rail)
        instrumentation.runOnMainSync { pin(scope, true) }
        try {
            Thread.sleep(1_000)
            focusRail(rail)
            pressUntilOn(folder.descriptor.displayName, KeyEvent.KEYCODE_DPAD_DOWN)
            shot("b5-pinned-row")
            key(KeyEvent.KEYCODE_MENU, 1_000)
            shot("b5-pin-menu")
            assertTrue(focusedWords().startsWith("Change icon"), "Menu opens the pinned place's own; focus is on \"${focusedWords()}\"")
            key(KeyEvent.KEYCODE_DPAD_CENTER, 1_200)
            shot("b5-pin-icons")
            key(KeyEvent.KEYCODE_BACK, 900)
            assertTrue(focusedWords().startsWith("Change icon"), "Back from the icons is in the menu; focus is on \"${focusedWords()}\"")
            key(KeyEvent.KEYCODE_BACK, 900)
            assertTrue(focusedWords().startsWith(folder.descriptor.displayName), "Back from the menu is on the row; focus is on \"${focusedWords()}\"")
        } finally {
            instrumentation.runOnMainSync { pin(scope, false) }
        }
    }

    // B-211 ------------------------------------------------------------------------------------------------------

    @Test
    fun upThroughADetailsPageComesBackToItsTop() {
        start()
        val rail = railRect()
        keyModality()
        goTo(Destination.Shows, rail)
        keyModality()
        focusCard(SHOW, rail)
        key(KeyEvent.KEYCODE_DPAD_CENTER, 1500)
        val id = idOf(SHOW, true)
        until("the show's page") { app.navigator.current.let { it is Destination.Details && it.itemId == id } }
        Thread.sleep(1000)
        val screen = context.resources.displayMetrics
        fun title() = nodes().filter { it.isHeading && it.isVisibleToUser && it.words() == SHOW }.minByOrNull { it.bounds().top }?.bounds()
        // The header is the page's first item: a node from the window's top edge, wide as the page, a good part of the screen high.
        // Its bottom edge is the page's offset: it is its whole height while the page is at its true top and less as it scrolls away.
        fun header() = nodes().firstOrNull {
            val b = it.bounds()
            it.className == "android.view.View" && !it.isFocusable && it.words().isEmpty() && b.top == 0 && b.width() >= 0.8 * screen.widthPixels &&
                b.height() > 0.25 * screen.heightPixels && b.height() < 0.9 * screen.heightPixels
        }?.bounds()
        val before = title()
        val headerAtTop = header()
        note("b211: arrival: title $before, header $headerAtTop, focus ${focusBounds()}")
        assertNotNull(before, "the title is on the page at first")
        assertNotNull(headerAtTop, "the header is on the page at first")
        shot("b211-1-top")
        repeat(8) { i ->
            key(KeyEvent.KEYCODE_DPAD_DOWN, 600)
            if (i == 3) shot("b211-2-down4")
        }
        shot("b211-3-down8")
        val scrolled = title()
        note("b211: after 8 presses down: title ${scrolled}, header ${header()}, focus ${focusBounds()}")
        assertTrue(scrolled == null || scrolled.top < before.top - 100, "the page scrolled down (title from ${before.top} to ${scrolled?.top}); otherwise it is too short for this check")
        repeat(14) { key(KeyEvent.KEYCODE_DPAD_UP, 600) }
        Thread.sleep(900)
        shot("b211-4-up14")
        val after = title()
        val headerAfter = header()
        note("b211: after 14 presses up: title $after, header $headerAfter, focus ${focusBounds()}, screen ${screen.widthPixels}x${screen.heightPixels}")
        assertNotNull(after, "the header's title is on screen after going up")
        assertNotNull(headerAfter, "the header is on screen after going up")
        assertEquals(0, headerAfter.top, "the header starts at the page's top edge")
        assertEquals(headerAtTop.bottom, headerAfter.bottom, "the header is whole again: its bottom edge is where it was on arrival (page offset 0)")
        assertTrue(after.top >= 0 && after.bottom <= screen.heightPixels, "the header's title is whole on screen: $after")
    }

    // B-212 ------------------------------------------------------------------------------------------------------

    /**
     * What the product says for a tablet (INPUT_MODEL.md, "Controller mapping": a remote's or keyboard's Menu; AppState,
     * SemanticAction.MENU): on a focused film or show Quick View opens, and Back closes it with focus back on the card;
     * on the navigation (or anywhere else) it does nothing that leaves the page. A controller's Start (F-P1) is not this key.
     */
    @Test
    fun menuOpensQuickViewOnACardAndDoesNothingOnTheNavigation() {
        start()
        val rail = railRect()
        keyModality()
        focusCard(FILMS[0], rail)
        key(KeyEvent.KEYCODE_MENU, 900)
        shot("b212-1-quick-view")
        note("b212: Menu on a card: quickView=${app.quickView}, destination ${app.navigator.current}")
        assertEquals(idOf(FILMS[0], false), app.quickView, "Menu on a card opens that card's Quick View")
        assertEquals(Destination.Home, app.navigator.current, "and stays on the page")
        key(KeyEvent.KEYCODE_BACK, 900)
        assertEquals(null, app.quickView, "Back closes Quick View")
        Thread.sleep(400)
        assertTrue(focusHolds(FILMS[0]), "focus is on the card again, at ${focusBounds()}")
        focusRail(rail)
        shot("b212-2-on-navigation")
        assertTrue(inRail(rail, focusBounds()), "focus is on the navigation")
        val samples = sampling(rail, 1200) { key(KeyEvent.KEYCODE_MENU, 300) }
        note("b212: Menu on the navigation: ${samples.size} samples, destinations ${samples.map { it.dest }.toSet()}, quickView=${app.quickView}, folderPicker=${app.folderPicker}, offlineOpen=${app.offlineOpen}")
        shot("b212-3-after-menu-on-navigation")
        assertEquals(setOf<Destination>(Destination.Home), samples.map { it.dest }.toSet(), "Menu on the navigation never left Home (Sources was not opened)")
        assertEquals(null, app.quickView, "and opened no Quick View")
        assertTrue(app.folderPicker == null && !app.offlineOpen, "and no sheet or picker")
        assertTrue(inRail(rail, focusBounds()), "focus stayed on the navigation")
    }

    // Layouts ----------------------------------------------------------------------------------------------------

    @Test
    fun layouts() {
        start()
        shot("layout-home"); dump("home")
        val rail = railRect()
        for ((name, destination) in listOf("movies" to Destination.Movies, "shows" to Destination.Shows)) {
            goTo(destination, rail)
            shot("layout-$name"); dump(name)
        }
        val id = idOf(SHOW, true)
        instrumentation.runOnMainSync { app.navigator.open(Destination.Details(id)) }
        until("the show's page") { app.navigator.current.let { it is Destination.Details && it.itemId == id } }
        Thread.sleep(1500)
        shot("layout-details"); dump("details")
        val film = idOf(FILMS[1], false)
        instrumentation.runOnMainSync { app.navigator.open(Destination.Details(film)) }
        until("the film's page") { app.navigator.current.let { it is Destination.Details && it.itemId == film } }
        Thread.sleep(1500)
        shot("layout-details-film")
        goTo(Destination.Search, rail)
        shot("layout-search")
        goTo(Destination.Settings, rail)
        shot("layout-settings"); dump("settings")
    }

    companion object {
        val FILMS = listOf("Amber Coast", "Birch Harbor", "Cedar Line", "Dune Signal", "Ember Court", "Fable Ridge", "Glass Orchard", "Heron Pass", "Iron Meadow", "Juniper Tide")
        const val SHOW = "Lantern Hill"

        /** Times each row is gone along, opened from and come back to: twelve in three rows. */
        private const val ROUNDS = 4
        const val ASKED = 10
        const val PRESSES = 50
    }
}
