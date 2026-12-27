package dev.reflux.ui

import dev.reflux.design.FormFactor
import dev.reflux.design.Motion
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * One set of motion rules (UX-14): every timing, curve, spring and scale has its name in `design/.../Motion.kt` and reaches
 * Compose through `theme/Theme.kt`, where motion is reduced in one place. What brings its own fails here.
 */
class MotionRulesTest {
    private val roots = listOf("ui/src/commonMain", "ui/src/jvmMain", "ui/src/androidMain", "android/app/src/main", "desktop/app/src/main")
    private val translator = "Theme.kt"

    private val forbidden = mapOf(
        // `Motion.x.tween()` has nothing between its brackets; Compose's own has.
        "a timing of its own" to Regex("""(?<![.\w])tween(<[^()]*>)?\(\s*[^)\s]|core\.tween|durationMillis"""),
        "a spring of its own" to Regex("""(?<![.\w])spring(<[^()]*>)?\(|core\.spring|dampingRatio|Spring\.(Damping|Stiffness)"""),
        "Compose's default movement" to Regex("""animateTo\((\w|\.|\[\w+])+\)|animateItem\(\)|animateContentSize\(\)"""),
        "a scale of its own" to Regex("""scale(In|Out)\([^\n]*,\s*[\d.]+f?\s*\)|scale[XY]\s*=\s*\d|initialScale\s*=\s*\d|targetScale\s*=\s*\d"""),
        "a second gate for reduced motion" to Regex("""LocalAccessibility\.current\.reduceMotion|accessibility\.reduceMotion(?!\s*$)"""),
    )

    private fun repository(): File = generateSequence(File("").absoluteFile) { it.parentFile }.first { File(it, "settings.gradle.kts").isFile }

    /** Code lines of every screen that break a rule, as "file:line what". */
    private fun broken(line: (File) -> List<String> = { it.readLines() }): List<String> = roots.map { File(repository(), it) }.filter { it.isDirectory }
        .flatMap { root -> root.walkTopDown().filter { it.extension == "kt" && it.name != translator }.toList() }
        .flatMap { file ->
            line(file).withIndex().filterNot { (_, text) -> text.trimStart().let { it.startsWith("//") || it.startsWith("*") || it.startsWith("/*") || it.startsWith("import ") } }
                .flatMap { (at, text) -> forbidden.filterValues { it.containsMatchIn(text) }.keys.map { "${file.name}:${at + 1} $it: ${text.trim().take(120)}" } }
        }

    @Test
    fun noScreenBringsItsOwnTimingOrScale() {
        assertTrue(roots.count { File(repository(), it).isDirectory } >= 3, "the sources are where this test looks")
        assertEquals(emptyList(), broken(), "every movement is named in Motion")
    }

    /** The rules themselves see what they are for. */
    @Test
    fun aTimingWrittenInAScreenIsFound() {
        for (line in listOf(
            "val a by animateFloatAsState(1f, tween(200))", "animationSpec = androidx.compose.animation.core.tween(600)", "x.animateTo(1f)",
            "spring(dampingRatio = 0.9f, stiffness = 500f)", "enter = scaleIn(Motion.sheetEnter.tween(), 0.9f)", "scaleX = 0.95f",
            "if (LocalAccessibility.current.reduceMotion) return",
        )) assertTrue(forbidden.values.any { it.containsMatchIn(line) }, line)
        for (line in listOf(
            "val a by animateFloatAsState(1f, Motion.focusChange.tween())", "x.animateTo(1f, Motion.settle.spring())", "scaleX = scale",
            "enter = scaleIn(Motion.sheetEnter.tween(), Motion.APPEAR).unlessStill()",
        )) assertTrue(forbidden.values.none { it.containsMatchIn(line) }, line)
    }

    /** The scan reads the sources and reports a line that breaks a rule, wherever in them it stands (AC-UX-14-1). */
    @Test
    fun theScanOfTheSourcesFindsATimingAddedToAnyFile() {
        for (extra in listOf("val a by animateFloatAsState(1f, tween(200))", "val b = spring<Float>(dampingRatio = 0.5f)", "Modifier.scale(0.9f); initialScale = 0.9f")) {
            val found = broken { it.readLines() + extra }
            assertTrue(found.size >= roots.map { File(repository(), it) }.filter { it.isDirectory }.sumOf { root -> root.walkTopDown().count { it.extension == "kt" && it.name != translator } }, "every file is read: $extra")
        }
        // A line that a comment or an import carries is not a movement.
        assertEquals(emptyList(), broken { listOf("// tween(200)", " * spring(dampingRatio = 1f)", "import androidx.compose.animation.core.tween") })
    }

    @Test
    fun nothingAppearsFromBelowNinetySevenHundredths() {
        assertEquals(0.97f, Motion.APPEAR)
        assertEquals(0.97f, Motion.PRESS)
        for (form in FormFactor.entries) {
            assertTrue(1f - Motion.profile(form).pageDepth >= Motion.APPEAR - 0.0001f, "$form")
            assertTrue(Motion.shake(form).let { it.swings <= 3 && it.durationMs < 400 }, "$form")
        }
        assertTrue(Motion.shake(FormFactor.TV).reachDp < Motion.shake(FormFactor.DESKTOP).reachDp, "a wrong PIN shakes less on a television")
    }

    /**
     * An icon that has two states changes through `IconSwap`, which `Button` and `IconButton` use inside (UX-04). A drawn `Icon(` whose
     * icon depends on a state, or two of them chosen by an `if`, is a plain swap. Nothing is excepted: an icon that is one thing in its place never matches.
     */
    private val plainSwap = Regex("""(?<![\w.])Icon\(\s*(if|when)\b|(?<![\w.])Icon\([^()]*(\([^()]*\))?[^()]*\)\s*else\s*Icon\(""")

    @Test
    fun noIconIsSwappedPlainly() {
        val swapped = plainSwap
        val found = roots.map { File(repository(), it) }.filter { it.isDirectory }
            .flatMap { root -> root.walkTopDown().filter { it.extension == "kt" }.toList() }
            .flatMap { file ->
                val text = file.readText().replace("\r\n", "\n")
                swapped.findAll(text).map { match ->
                    val at = text.substring(0, match.range.first).count { it == '\n' } + 1
                    "${file.name}:$at ${match.value.trim()}"
                }.toList()
            }
        assertEquals(emptyList(), found, "an icon that becomes another goes through IconSwap, or IconButton and Button")
        // The two that do the swapping, and the places that used to draw it themselves.
        val controls = File(repository(), "ui/src/commonMain/kotlin/dev/reflux/ui/components/Controls.kt").readText()
        assertTrue(Regex("""IconSwap\(icon""").findAll(controls).count() >= 2, "Button and IconButton draw their icon with IconSwap")
        for (swapper in listOf("DownloadSign.kt" to "IconSwap(\n            if (moving) Icon.DOWNLOADING", "EpisodeRows.kt" to "DownloadGlyph(", "SourcesScreen.kt" to "IconSwap(icon, size = 22.dp)")) {
            val file = roots.map { File(repository(), it) }.filter { it.isDirectory }.flatMap { r -> r.walkTopDown().filter { it.name == swapper.first }.toList() }.single()
            assertTrue(swapper.second in file.readText().replace("\r\n", "\n"), "${swapper.first} swaps through IconSwap")
        }
    }

    /** The search itself sees what it is for. */
    @Test
    fun aPlainSwapIsFound() {
        val swapped = plainSwap
        for (line in listOf("Icon(if (on) Icon.HEART_FILLED else Icon.HEART, size = 20.dp)", "if (on) Icon(Icon.PAUSE) else Icon(Icon.PLAY)", "Icon(\n if (x) Icon.A else Icon.B,", "Icon(\n if (a) Icon.A else Icon.B)"))
            assertTrue(swapped.containsMatchIn(line), line)
        for (line in listOf("IconSwap(if (on) Icon.A else Icon.B)", "IconButton(if (on) Icon.A else Icon.B, \"x\", {})", "if (busy) Icon(Icon.CHECK)", "Icon(icon, size = 12.dp)"))
            assertTrue(!swapped.containsMatchIn(line), line)
    }
}
