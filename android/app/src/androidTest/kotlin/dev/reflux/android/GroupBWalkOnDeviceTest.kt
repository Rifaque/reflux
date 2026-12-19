package dev.reflux.android

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Rect
import android.view.KeyEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.reflux.android.storage.DocumentTreeSource
import dev.reflux.ui.state.AppState
import dev.reflux.library.createProfile
import dev.reflux.library.deleteProfile
import dev.reflux.library.setPin
import dev.reflux.ui.state.Destination
import dev.reflux.ui.state.InputKind
import dev.reflux.ui.state.KeyboardKey
import dev.reflux.ui.state.KeyboardLayout
import dev.reflux.ui.state.ProfileGate
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Beta 3's focus issues walked on a device (or emulator) with a remote's keys and a controller's: B2-018, Home entered from its
 * navigation every time; B2-017 and B2-019, a focused card whole, with a screenshot of every step for a person to look at
 * (`walks/groupb-...`), since a card's words are not in the accessibility tree apart from it. It plays in the application's own
 * library, so it belongs to a scratch (debug) build.
 */
@RunWith(AndroidJUnit4::class)
class GroupBWalkOnDeviceTest {
    private val instrumentation get() = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val environment get() = (context.applicationContext as RefluxApplication).environment
    private lateinit var directory: File
    private lateinit var folder: DocumentTreeSource
    private var activity: Activity? = null
    private lateinit var app: AppState
    private val television get() = context.packageManager.hasSystemFeature(android.content.pm.PackageManager.FEATURE_LEANBACK)
    private val wide get() = television || context.resources.configuration.smallestScreenWidthDp >= 600
    private val shots get() = File(if (television) context.filesDir else context.getExternalFilesDir(null), "walks").also { it.mkdirs() }
    private val model = android.os.Build.MODEL.replace(' ', '_')
    private val density get() = context.resources.displayMetrics.density

    /** A remote's or keyboard's keys, or a controller's. */
    private enum class Hand(val source: String) { REMOTE(""), CONTROLLER("gamepad ") }

    @Before
    fun setUp() {
        directory = File(context.filesDir, "walkb-${System.nanoTime()}").also { it.mkdirs() }
        val names = listOf(
            "Amber Coast", "Blue Meridian and the Very Long Road Home to Harbour", "Cinder", "Delta Nine", "Evening Light", "Far Field",
            "Glass Harbour", "Hollow Pine", "Iron Tide", "Juniper", "Kestrel", "Long Shadow", "Marrow", "Northbound",
        )
        for ((i, name) in names.withIndex()) {
            File(directory, "$name (${2000 + i})/$name.${2000 + i}.mp4").also { it.parentFile.mkdirs() }
                .outputStream().use { out -> instrumentation.context.assets.open("red.mp4").use { it.copyTo(out) } }
        }
        folder = DocumentTreeSource(FolderTree(directory), "test://walkb", "Walk B")
        environment.library.addSource(folder, "test://walkb")
        environment.registry.register(folder)
        runBlocking { environment.pipeline.refresh(folder.descriptor.id) }
        for (title in listOf("Amber Coast", "Cinder", "Delta Nine", "Juniper")) {
            environment.library.movies().firstOrNull { it.item.title == title }?.let { environment.library.stopped(it.item.id, 1_800_000, 7_200_000) }
        }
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
    }

    private fun until(what: String, timeoutMs: Long = 20_000, condition: () -> Boolean) {
        val end = System.currentTimeMillis() + timeoutMs
        while (!condition()) {
            if (System.currentTimeMillis() > end) throw AssertionError("Timed out waiting for $what")
            Thread.sleep(50)
        }
    }

    private fun nodes(fresh: Boolean = true): List<AccessibilityNodeInfo> {
        val out = ArrayList<AccessibilityNodeInfo>()
        fun walk(node: AccessibilityNodeInfo?) {
            if (node == null) return
            // Before Android 14 the cache cannot be cleared: each is read again instead (Fire OS 8 is Android 11).
            if (fresh && android.os.Build.VERSION.SDK_INT < 34 && !node.refresh()) return
            out += node
            for (i in 0 until node.childCount) walk(node.getChild(i))
        }
        // The tree as it is, not as it was last read: where focus has gone is not always told of.
        if (fresh && android.os.Build.VERSION.SDK_INT >= 34) instrumentation.uiAutomation.clearCache()
        walk(instrumentation.uiAutomation.rootInActiveWindow)
        return out
    }

    private fun AccessibilityNodeInfo.words() = (text ?: contentDescription)?.toString().orEmpty()
    private fun AccessibilityNodeInfo.bounds() = Rect().also(::getBoundsInScreen)
    private fun says(words: String) = nodes().any { it.isVisibleToUser && words in it.words() }

    private fun shot(name: String) {
        val bitmap: Bitmap = instrumentation.uiAutomation.takeScreenshot() ?: return
        File(shots, "groupb-$model-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    private fun press(hand: Hand, keyCode: Int, settle: Long = 600) {
        // Until the command has ended, which is when the key has been sent: on a television stick that alone is the best part of a second.
        instrumentation.uiAutomation.executeShellCommand("input ${hand.source}keyevent $keyCode")
            .let { android.os.ParcelFileDescriptor.AutoCloseInputStream(it).use { out -> out.readBytes() } }
        Thread.sleep(settle)
    }

    private fun focused(): AccessibilityNodeInfo? = nodes().lastOrNull { it.isFocused && it.isFocusable }
    private fun where() = focused()?.let { "${it.words().take(40)} ${it.bounds()}" } ?: "nothing"

    /** The navigation is at the left of these screens, and what has focus there is one of its short entries. */
    private fun inNavigation() = focused()?.bounds()?.let { it.centerX() < 160 * density && it.width() < 320 * density && it.height() < 100 * density && it.left < 60 * density } == true

    private fun home() {
        until("Home", 30_000) { app.profileGate == null && app.navigator.current == Destination.Home && says("Continue Watching") }
        Thread.sleep(1_500)
    }

    /** B2-018: into the navigation and back, with a remote and with a controller, Home standing or just made: each reaches the page. */
    @Test
    fun homeIsEnteredFromItsNavigationEveryTime() {
        assumeTrue(wide)
        start()
        home()
        val failures = mutableListOf<String>()
        var entries = 0
        for (hand in Hand.values()) {
            press(hand, KeyEvent.KEYCODE_DPAD_DOWN)
            repeat(10) { round ->
                var steps = 0
                while (!inNavigation() && steps++ < 14) press(hand, KeyEvent.KEYCODE_DPAD_LEFT, 400)
                if (!inNavigation()) {
                    failures += "$hand $round: Left never reached the navigation (${where()})"
                    shot("b2018-$hand-$round-left")
                }
                if (round % 2 == 1) {
                    // Another page by the navigation and back, so that Home has only just been made.
                    press(hand, KeyEvent.KEYCODE_DPAD_DOWN)
                    press(hand, KeyEvent.KEYCODE_DPAD_CENTER, 1_000)
                    if (app.navigator.current == Destination.Home) failures += "$hand $round: another page was not reached, so Home was not made again"
                    var back = 0
                    while (!inNavigation() && back++ < 14) press(hand, KeyEvent.KEYCODE_DPAD_LEFT, 400)
                    press(hand, KeyEvent.KEYCODE_DPAD_UP)
                    press(hand, KeyEvent.KEYCODE_DPAD_CENTER, 120)
                }
                if (app.navigator.current != Destination.Home) failures += "$hand $round: on ${app.navigator.current}"
                press(hand, KeyEvent.KEYCODE_DPAD_RIGHT, 100)
                entries++
                val end = System.currentTimeMillis() + 4_000
                while (System.currentTimeMillis() < end && (focused() == null || inNavigation())) Thread.sleep(80)
                if (focused() == null || inNavigation()) {
                    failures += "$hand $round: not in the page (${where()})"
                    shot("b2018-$hand-$round")
                }
            }
            shot("b2018-$hand-end")
        }
        android.util.Log.i("GROUPB", "home entries $entries, failures ${failures.size}")
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /** B2-017, B2-019: down through Home and Movies and up again; what has focus is whole on the screen at every step. */
    @Test
    fun aFocusedCardIsWhole() {
        assumeTrue(wide)
        start()
        home()
        val metrics = context.resources.displayMetrics
        val failures = mutableListOf<String>()
        var looked = 0
        for (hand in Hand.values()) for (page in listOf<Destination.Section>(Destination.Home, Destination.Movies)) {
            instrumentation.runOnMainSync { app.go(page) }
            Thread.sleep(1_500)
            press(hand, KeyEvent.KEYCODE_DPAD_RIGHT)
            val way = List(5) { KeyEvent.KEYCODE_DPAD_DOWN } + List(2) { KeyEvent.KEYCODE_DPAD_RIGHT } + List(5) { KeyEvent.KEYCODE_DPAD_UP }
            for ((step, key) in way.withIndex()) {
                press(hand, key, 900)
                val at = focused()?.bounds() ?: continue
                if (at.height() < 90 * density || inNavigation()) continue
                looked++
                // A node that is cut is reported as far as the screen's edge.
                if (at.top <= 0 || at.bottom >= metrics.heightPixels || at.left < 0 || at.right > metrics.widthPixels) failures += "$hand $page $step: ${where()}"
                shot("b2017-$hand-${page::class.java.simpleName}-${step.toString().padStart(2, '0')}")
            }
        }
        android.util.Log.i("GROUPB", "cards $looked, not whole ${failures.size}")
        assertTrue(looked >= 12, "only $looked cards were reached")
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    private fun tap(x: Float, y: Float) {
        val down = android.os.SystemClock.uptimeMillis()
        for ((action, at) in listOf(android.view.MotionEvent.ACTION_DOWN to down, android.view.MotionEvent.ACTION_UP to down + 60)) {
            val event = android.view.MotionEvent.obtain(down, at, action, x, y, 0).apply { source = android.view.InputDevice.SOURCE_TOUCHSCREEN }
            instrumentation.uiAutomation.injectInputEvent(event, true)
            event.recycle()
        }
    }

    private fun AccessibilityNodeInfo.pressable(): AccessibilityNodeInfo {
        var n: AccessibilityNodeInfo = this
        while (!n.isClickable) n = n.parent ?: return this
        return n
    }

    private fun keyboardShown() = instrumentation.uiAutomation.windows.any { it.type == android.view.accessibility.AccessibilityWindowInfo.TYPE_INPUT_METHOD }

    /** B-096: with the system keyboard up, Search's suggestions are where accessibility says: a finger put there chooses them. */
    @Test
    fun withTheKeyboardUpWhatIsReportedIsWhereItIs() {
        assumeTrue(!television)
        start()
        home()
        val info = instrumentation.uiAutomation.serviceInfo
        info.flags = info.flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        instrumentation.uiAutomation.serviceInfo = info
        // Recent searches (the walks' own) listed above the index put it under the keyboard on a tablet on its side (the Pad 7,
        // 2026-12-07): they are cleared first, with the page's own Clear.
        instrumentation.runOnMainSync { app.go(Destination.Search) }
        until("Search to clear") { app.navigator.current == Destination.Search && nodes().any { it.isEditable } }
        nodes().firstOrNull { it.words() == "Clear" && it.isVisibleToUser }?.pressable()?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
        Thread.sleep(500)
        val failures = mutableListOf<String>()
        var chosen = 0
        // What is pressed is Search's own Shows tab, under the field (the rail has a Shows too, beside it). The idle page's quick
        // find "Not seen yet", which this walk pressed before, left Search with 2d270cf4 (2026-12-15); the tabs are what the idle
        // page offers a finger now. Pressed, the search is narrowed to shows.
        fun shows(fresh: Boolean): Rect? {
            val field = nodes(fresh).firstOrNull { it.isEditable }?.let { Rect().also(it::getBoundsInScreen) } ?: return null
            return nodes(fresh).filter { it.words() == "Shows" }.map { it.pressable() }.map { n -> Rect().also(n::getBoundsInScreen) }
                .firstOrNull { it.left >= field.left && it.top >= field.bottom }
        }
        repeat(6) { round ->
            instrumentation.runOnMainSync { app.searchQuery = ""; app.searchScope = dev.reflux.ui.state.SearchScope.ALL; app.go(Destination.Home) }
            // The last round's keyboard goes with its page; until it has, it would be taken for this round's (once in ten on a phone).
            until("round $round: the last keyboard gone", 8_000) { !keyboardShown() }
            Thread.sleep(800)
            instrumentation.runOnMainSync { app.go(Destination.Search) }
            until("Search") { app.navigator.current == Destination.Search && nodes().any { it.isEditable } }
            val before = shows(fresh = true)
            if (!keyboardShown()) nodes().first { it.isEditable }.bounds().let { tap(it.exactCenterX(), it.exactCenterY()) }
            until("the keyboard", 8_000) { keyboardShown() }
            Thread.sleep(1_200)
            // Moved as well, where there is room to: by a finger, with the keyboard up.
            if (round % 2 == 1) {
                val from = nodes().first { it.isEditable }.bounds().bottom + 90f
                val down = android.os.SystemClock.uptimeMillis()
                for (i in 0..10) {
                    val action = if (i == 0) android.view.MotionEvent.ACTION_DOWN else if (i == 10) android.view.MotionEvent.ACTION_UP else android.view.MotionEvent.ACTION_MOVE
                    val event = android.view.MotionEvent.obtain(down, down + i * 30, action, context.resources.displayMetrics.widthPixels * 0.6f, from - i * 14f, 0).apply { source = android.view.InputDevice.SOURCE_TOUCHSCREEN }
                    instrumentation.uiAutomation.injectInputEvent(event, true)
                    event.recycle()
                    Thread.sleep(16)
                }
                Thread.sleep(1_200)
            }
            fun at(fresh: Boolean) = shows(fresh)
            val told = at(fresh = false)
            val now = at(fresh = true)
            // The system's keyboard, as it is now; if it has gone, what is there instead is said.
            val windows = instrumentation.uiAutomation.windows
            val ime = windows.firstOrNull { it.type == android.view.accessibility.AccessibilityWindowInfo.TYPE_INPUT_METHOD }
                ?: throw AssertionError("round $round: the keyboard went away after it came (moved: ${round % 2 == 1}); windows: " +
                    windows.joinToString { "${it.type}:${it.title}:${it.isFocused}" } + "; field focused: ${nodes().firstOrNull { it.isEditable }?.isFocused}; query \"${app.searchQuery}\"")
            val keyboard = Rect().also { r -> ime.getBoundsInScreen(r) }
            android.util.Log.i("GROUPB", "b096 round $round: without the keyboard, or as it came, $before; as told $told, as it is $now, the keyboard $keyboard")
            shot("b096-$round")
            if (now == null || now.exactCenterY() >= keyboard.top) {
                android.util.Log.i("GROUPB", "b096 round $round: under the keyboard, and not said to be in sight: $now")
                if (now != null) failures += "round $round: said to be at $now, the keyboard at $keyboard"
                // Put away, it is there.
                instrumentation.uiAutomation.performGlobalAction(android.accessibilityservice.AccessibilityService.GLOBAL_ACTION_BACK)
                until("the keyboard gone", 8_000) { !keyboardShown() }
                until("round $round: what was under the keyboard, once it is away", 8_000) { at(fresh = true) != null }
            } else {
                tap(now.exactCenterX(), now.exactCenterY())
                val end = System.currentTimeMillis() + 3_000
                while (app.searchScope != dev.reflux.ui.state.SearchScope.SHOWS && System.currentTimeMillis() < end) Thread.sleep(50)
                if (app.searchScope != dev.reflux.ui.state.SearchScope.SHOWS) failures += "round $round: a finger at $now chose nothing" else chosen++
            }
            if (told != now) android.util.Log.i("GROUPB", "b096 round $round: what had been told was not so")
        }
        android.util.Log.i("GROUPB", "b096 chosen by a finger: $chosen of 6")
        assertTrue(chosen > 0, "a finger chose it at least once")
        assertTrue(failures.isEmpty(), failures.joinToString("\n"))
    }

    /**
     * B-096's neighbour: what an accessibility client was told is where things are, after a page has been scrolled (no keyboard
     * is up here, and no screen reader's own outline or double tap is looked at). With
     * `-e screenReader <component>` that service is turned on for the test (an emulator's); without it, none is, and then the
     * toolkit tells nobody anything: UiAutomation is not a service to it. Nothing here clears what was told.
     */
    @Test
    fun aScreenReaderIsToldWhereThingsHaveMoved() {
        assumeTrue(!television)
        val reader = InstrumentationRegistry.getArguments().getString("screenReader")
        val automation = instrumentation.getUiAutomation(android.app.UiAutomation.FLAG_DONT_SUPPRESS_ACCESSIBILITY_SERVICES)
        fun shell(command: String) = automation.executeShellCommand(command).let { android.os.ParcelFileDescriptor.AutoCloseInputStream(it).bufferedReader().readText().trim() }
        val before = shell("settings get secure enabled_accessibility_services")
        val was = shell("settings get secure accessibility_enabled")
        try {
            if (reader != null) {
                shell("settings put secure enabled_accessibility_services $reader")
                shell("settings put secure accessibility_enabled 1")
                Thread.sleep(4_000)
            }
            start()
            until("Home", 30_000) { app.profileGate == null && app.navigator.current == Destination.Home }
            Thread.sleep(1_500)
            val services = (context.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE) as android.view.accessibility.AccessibilityManager)
                .getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_ALL_MASK).map { it.id }
            fun tree(fresh: Boolean): List<AccessibilityNodeInfo> {
                val out = ArrayList<AccessibilityNodeInfo>()
                fun walk(node: AccessibilityNodeInfo?) {
                    if (node == null) return
                    out += node
                    for (i in 0 until node.childCount) walk(node.getChild(i))
                }
                if (fresh && android.os.Build.VERSION.SDK_INT >= 34) automation.clearCache()
                walk(automation.windows.firstOrNull { it.type == android.view.accessibility.AccessibilityWindowInfo.TYPE_APPLICATION && it.root?.packageName == context.packageName }?.root ?: automation.rootInActiveWindow)
                return out
            }
            val info = automation.serviceInfo
            info.flags = info.flags or android.accessibilityservice.AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
            automation.serviceInfo = info
            var moved = 0
            var compared = 0
            val wrong = mutableListOf<String>()
            for (page in listOf(Destination.Movies, Destination.Search, Destination.Movies, Destination.Search, Destination.Movies, Destination.Search)) {
                instrumentation.runOnMainSync { app.go(page) }
                Thread.sleep(2_500)
                fun places(fresh: Boolean) = tree(fresh).filter { it.isVisibleToUser && it.words().isNotEmpty() && it.isClickable || it.words() == "Not seen yet" || it.words() == "Under 2 hours" }.associate { it.words() to it.bounds() }
                val first = places(fresh = true)
                val list = tree(fresh = false).filter { it.isScrollable }.maxByOrNull { it.bounds().height() }
                val scrolled = list?.performAction(AccessibilityNodeInfo.ACTION_SCROLL_FORWARD)
                Thread.sleep(2_000)
                val told = places(fresh = false)
                val now = places(fresh = true)
                if (now != first) moved++
                compared += now.keys.count { it in told && now[it] != first[it] }
                for ((words, at) in now) if (told[words] != null && told[words] != at) wrong += "$page $words: told ${told[words]}, is $at"
                android.util.Log.i("GROUPB", "told $page scrolled=$scrolled moved=${now != first} things=${now.size} wrong=${now.count { (w, at) -> told[w] != null && told[w] != at }} unknown=${now.keys.count { it !in told }}")
            }
            android.util.Log.i("GROUPB", "services $services, pages moved $moved, wrong ${wrong.size}: ${wrong.take(3)}")
            if (reader != null) {
                assertTrue(services.isNotEmpty(), "the screen reader is on")
                assertTrue(moved > 0 && compared >= 3, "enough moved to compare: pages $moved, things $compared")
                assertTrue(wrong.isEmpty(), wrong.joinToString("\n"))
            }
        } finally {
            if (reader != null) {
                shell("settings put secure enabled_accessibility_services ${before.ifEmpty { "null" }}")
                shell("settings put secure accessibility_enabled ${was.ifEmpty { "0" }}")
            }
        }
    }

    /** The buttons from one key to another, as few as there are. */
    private fun way(layout: KeyboardLayout, from: KeyboardKey, to: KeyboardKey): List<Int> {
        val moves = listOf(KeyEvent.KEYCODE_DPAD_LEFT to (-1 to 0), KeyEvent.KEYCODE_DPAD_RIGHT to (1 to 0), KeyEvent.KEYCODE_DPAD_UP to (0 to -1), KeyEvent.KEYCODE_DPAD_DOWN to (0 to 1))
        val seen = hashMapOf(from to emptyList<Int>())
        val queue = ArrayDeque(listOf(from))
        while (queue.isNotEmpty()) {
            val here = queue.removeFirst()
            if (here == to) return seen.getValue(here)
            for ((key, d) in moves) layout.neighbour(here, d.first, d.second)?.let { next -> if (next !in seen) { seen[next] = seen.getValue(here) + key; queue += next } }
        }
        throw AssertionError("$to cannot be reached from $from")
    }

    private fun pad(keyCode: Int, settle: Long = 160) = press(Hand.CONTROLLER, keyCode, settle)

    private fun choose(key: KeyboardKey) {
        val session = app.keyboard ?: throw AssertionError("no keyboard")
        for (move in way(session.layout, session.chosen, key)) pad(move)
        until("$key to be chosen, it is ${session.chosen}", 4_000) { session.chosen == key }
        pad(KeyEvent.KEYCODE_BUTTON_A)
    }

    private fun letter(c: Char) = KeyboardKey.Type(c.toString())

    private fun written(expected: String) = until("\"$expected\" to be written, it is \"${app.searchQuery}\"", 4_000) { app.searchQuery == expected }

    /** B2-013: a whole text with a controller: capitals, a number, a symbol, spaces, erasing, Enter; results in sight. */
    @Test
    fun aControllerWritesAWholeText() {
        assumeTrue(wide)
        start()
        home()
        pad(KeyEvent.KEYCODE_DPAD_DOWN, 600)
        instrumentation.runOnMainSync { app.searchQuery = ""; app.go(Destination.Search) }
        until("Search") { app.navigator.current == Destination.Search }
        Thread.sleep(1_200)
        repeat(3) { if (app.keyboard == null) { pad(KeyEvent.KEYCODE_BUTTON_A, 900) } }
        until("the Reflux keyboard") { app.keyboard != null }
        pad(KeyEvent.KEYCODE_BUTTON_THUMBL)
        choose(letter('i'))
        for (c in "ron") choose(letter(c))
        written("Iron")
        Thread.sleep(1_200)
        shot("b2013-results")
        assertTrue(says("Iron Tide") || nodes().any { it.isVisibleToUser && "Iron Tide" in it.contentDescription?.toString().orEmpty() }, "what is found is in sight above the keyboard")
        pad(KeyEvent.KEYCODE_BUTTON_Y)
        choose(letter('1'))
        choose(KeyboardKey.Space)
        pad(KeyEvent.KEYCODE_BUTTON_L2, 400)
        choose(letter('&'))
        written("Iron 1 &")
        shot("b2013-symbols")
        choose(KeyboardKey.Page)
        pad(KeyEvent.KEYCODE_BUTTON_X)
        choose(KeyboardKey.Erase)
        written("Iron 1")
        pad(KeyEvent.KEYCODE_BUTTON_L1)
        choose(KeyboardKey.Shift)
        choose(letter('x'))
        written("Iron X1")
        choose(KeyboardKey.Clear)
        written("")
        for (c in "juniper") choose(letter(c))
        choose(KeyboardKey.Done)
        until("Enter puts it away") { app.keyboard == null }
        assertEquals("juniper", app.searchQuery)
        shot("b2013-entered")
    }

    /** B2-014: a PIN with a controller: a wrong one refused, a digit erased, the right one let in. */
    @Test
    fun aControllerEntersAPin() {
        assumeTrue(wide)
        val sam = environment.library.createProfile("Walk B Sam")
        try {
            environment.library.setPin(sam, "2580", environment.pinKey)
            start()
            until("the profiles") { app.profiles.any { it.name == "Walk B Sam" && it.hasPin } }
            Thread.sleep(1_500)
            instrumentation.runOnMainSync { if (app.profileGate != null) app.chooseProfile(app.profiles.first { it.name != "Walk B Sam" }) }
            home()
            pad(KeyEvent.KEYCODE_DPAD_DOWN, 600)
            instrumentation.runOnMainSync { app.chooseProfile(app.profiles.first { it.name == "Walk B Sam" }) }
            until("the question") { app.profileGate is ProfileGate.Unlock }
            Thread.sleep(900)
            pad(KeyEvent.KEYCODE_DPAD_DOWN, 500)
            repeat(3) { if (app.keyboard == null) pad(KeyEvent.KEYCODE_BUTTON_A, 900) }
            until("the pad") { app.keyboard?.kind == InputKind.PIN }
            shot("b2014-pad")
            for (c in "2589") choose(letter(c))
            pad(KeyEvent.KEYCODE_BUTTON_START, 600)
            until("refused") { (app.profileGate as? ProfileGate.Unlock)?.attempt == 1 }
            repeat(3) { if (app.keyboard == null) pad(KeyEvent.KEYCODE_BUTTON_A, 900) }
            until("the pad again") { app.keyboard?.kind == InputKind.PIN }
            choose(letter('7'))
            pad(KeyEvent.KEYCODE_BUTTON_X)
            for (c in "2580") choose(letter(c))
            if (app.profileGate != null) pad(KeyEvent.KEYCODE_BUTTON_START, 600)
            until("let in") { app.profileGate == null }
            until("no pad left") { app.keyboard == null }
        } finally {
            runCatching { instrumentation.runOnMainSync { app.chooseProfile(app.profiles.first { it.name != "Walk B Sam" }) } }
            Thread.sleep(800)
            runCatching { environment.library.deleteProfile(sam, "2580", environment.pinKey) }
        }
    }

    /** B2-009: Start shrinks a sidebar to its icons and back, focus kept; where there is a rail it opens Sources (the 2026-11-24 decision). */
    @Test
    fun startShrinksTheSidebarOrOpensSources() {
        assumeTrue(wide)
        start()
        home()
        pad(KeyEvent.KEYCODE_DPAD_DOWN, 900)
        var steps = 0
        while ((focused() == null || inNavigation()) && steps++ < 4) pad(KeyEvent.KEYCODE_DPAD_RIGHT, 900)
        assertTrue(focused() != null && !inNavigation(), "focus is in the page before Start: ${where()}")
        android.util.Log.i("GROUPB", "b2009 before: ${where()} after $steps right")
        // What Reflux says it has: a tablet of 1164 dp, as the Pad 7, has the rail.
        val sidebar = AppState::class.java.methods.first { it.name.startsWith("getNavigationCollapsible") }.invoke(app) as Boolean
        android.util.Log.i("GROUPB", "b2009 at ${context.resources.configuration.screenWidthDp} dp: ${if (sidebar) "a sidebar" else "no sidebar"}")
        if (sidebar) {
            val was = app.navigationCollapsed
            // What has focus, told by the platform's own identity for it; its place changes with the page's width.
            val before = focused()
            repeat(6) { n ->
                pad(KeyEvent.KEYCODE_BUTTON_START, 900)
                assertEquals(if (n % 2 == 0) !was else was, app.navigationCollapsed, "press ${n + 1}")
                assertTrue(focused() != null && !inNavigation() && focused() == before, "focus is where it was: ${where()}")
                android.util.Log.i("GROUPB", "b2009 press ${n + 1}: collapsed ${app.navigationCollapsed}, ${where()}")
                assertEquals(Destination.Home, app.navigator.current)
                if (n < 2) shot("b2009-$n")
            }
            // Faster than the sidebar moves, so not waited for.
            repeat(7) { instrumentation.uiAutomation.executeShellCommand("input ${Hand.CONTROLLER.source}keyevent ${KeyEvent.KEYCODE_BUTTON_START}").close(); Thread.sleep(40) }
            until("the last of seven quick presses", 6_000) { app.navigationCollapsed != was }
            pad(KeyEvent.KEYCODE_BUTTON_START, 900)
            assertEquals(was, app.navigationCollapsed)
        } else {
            pad(KeyEvent.KEYCODE_BUTTON_START, 900)
            until("Sources") { app.navigator.current == Destination.Sources }
            if (television) {
                // A television's Back never leaves a section from its page: it goes to the navigation first (NAVIGATION.md, section 2).
                until("focus in Sources") { focused() != null && !inNavigation() }
                pad(KeyEvent.KEYCODE_BUTTON_B, 900)
                until("the navigation") { inNavigation() }
                assertEquals(Destination.Sources, app.navigator.current)
            }
            pad(KeyEvent.KEYCODE_BUTTON_B, 900)
            until("Home again") { app.navigator.current == Destination.Home }
        }
    }
}
