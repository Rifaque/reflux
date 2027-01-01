package dev.reflux.ui

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isFocused
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.unit.dp
import dev.reflux.core.input.Key
import dev.reflux.ui.components.Segments
import dev.reflux.ui.components.segmentsAcross
import dev.reflux.ui.state.SettingsCategory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** The answers of a setting in one surface: whole words, even rows, one of them chosen, for every size and way of pressing. */
@OptIn(ExperimentalTestApi::class)
class SegmentsTest {
    private val pages = listOf("Home", "Movies", "Shows", "Downloads")
    private val subtitles = listOf("Never", "When the sound is foreign", "Only forced lines", "Always")
    private val limits = listOf("Automatic", "2 GB", "5 GB", "10 GB", "20 GB", "50 GB")
    private val long = listOf("Ausschließlich erzwungene Untertitelzeilen anzeigen, auch ohne Ton", "Nie")

    private val radio = SemanticsMatcher("an answer") { it.config.getOrNull(SemanticsProperties.Role) == Role.RadioButton }

    private fun DesktopComposeUiTest.answers() = onAllNodes(radio).fetchSemanticsNodes()
    private fun DesktopComposeUiTest.chosen() = answers().filter { it.config.getOrNull(SemanticsProperties.Selected) == true }
        .map { it.config[SemanticsProperties.Text].first().text }
    private fun DesktopComposeUiTest.rows() = answers().groupBy { it.positionInRoot.y }.values.map { it.size }

    @Test
    fun theyStandSideBySideInEvenRowsOrUnderOneAnother() {
        assertEquals(4, segmentsAcross(400.dp, 4, 90.dp))
        assertEquals(2, segmentsAcross(300.dp, 4, 90.dp))
        assertEquals(1, segmentsAcross(300.dp, 4, 200.dp))
        assertEquals(1, segmentsAcross(500.dp, 4, 200.dp), "long answers are a list, not a grid")
        assertEquals(3, segmentsAcross(320.dp, 6, 90.dp))
        assertEquals(1, segmentsAcross(400.dp, 5, 90.dp), "five do not make even rows of two")
        assertEquals(1, segmentsAcross(100.dp, 1, 90.dp))
    }

    @Test
    fun everyWordIsWholeAtEverySizeAndTextSize() {
        for (width in listOf(320, 411, 600, 960, 1440)) for (text in listOf(1f, 1.5f, 2f)) for (options in listOf(pages, subtitles, limits, long)) {
            component(width = width, height = 900, fontScale = text, content = { Segments("Question", options.map { it to it }, options[1]) {} }) {
                val answers = answers()
                assertEquals(options.size, answers.size)
                assertTrue(rows().distinct().size == 1, "even rows at $width, $text: ${rows()}")
                assertTrue(answers.map { it.size.width }.let { it.max() - it.min() } <= 1, "equally wide")
                for (answer in answers) {
                    val layouts = ArrayList<androidx.compose.ui.text.TextLayoutResult>()
                    answer.config[androidx.compose.ui.semantics.SemanticsActions.GetTextLayoutResult].action!!(layouts)
                    layouts.forEach {
                        assertTrue(!it.hasVisualOverflow, "${answer.config[SemanticsProperties.Text]} is cut at $width, $text")
                        if (rows().first() > 1) assertEquals(1, it.lineCount, "${answer.config[SemanticsProperties.Text]} on one line at $width, $text")
                    }
                    assertTrue(answer.positionInRoot.x >= 0 && answer.positionInRoot.x + answer.size.width <= width)
                }
            }
        }
    }

    @Test
    fun theKeysMoveAmongThemAndChoose() {
        television(populated()) { app ->
            openSettings(app, SettingsCategory.APPEARANCE)
            val movies = radio and hasText("Movies")
            clearOfTheBar("Open on")
            onNode(movies).requestFocus()
            remote(app, Key.ARROW_RIGHT)
            waitForIdle()
            assertEquals("Shows", onNode(isFocused()).fetchSemanticsNode().config[SemanticsProperties.Text].first().text)
            assertTrue("Home" in chosen() && "Shows" !in chosen(), "moving chooses nothing: ${chosen()}")
            remote(app, Key.DPAD_CENTER)
            await("Shows to be chosen", state = { chosen() }) { "Shows" in chosen() && "Home" !in chosen() }
            onNode(movies).performClick()
            await("a click to choose", state = { chosen() }) { "Movies" in chosen() && "Shows" !in chosen() }
            onNodeWithContentDescription("Open on").assertExists("the group says what it asks")
        }
    }

    /** Pictures of the three settings on their pages, at the sizes pages are reviewed at. */
    @Test
    fun onTheirPages() {
        for (size in ReviewSize.entries) for ((category, question) in listOf(SettingsCategory.APPEARANCE to "Open on", SettingsCategory.SUBTITLES to "When subtitles show", SettingsCategory.DOWNLOADS to "Storage for automatic downloads")) {
            screen(populated(), FakePlatform(television = size.television), (size.width * size.density).toInt().let { if (size.television) 1920 else size.width }, if (size.television) 1080 else size.height) { app ->
                openSettings(app, category)
                if (onAllNodes(hasText(question)).fetchSemanticsNodes().isEmpty()) return@screen
                clearOfTheBar(question)
                waitForIdle()
                save("segments-${category.name.lowercase()}-${size.name.lowercase()}")
                assertTrue(answers().isNotEmpty())
            }
        }
    }
}
