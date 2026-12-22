package dev.reflux.ui

import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import dev.reflux.ui.components.Button
import dev.reflux.ui.theme.LocalTypography
import dev.reflux.ui.theme.Text
import dev.reflux.ui.theme.breaksAWord
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-275: at large text sizes a title's words stay whole, and a button's words stay clear of its edge. */
@OptIn(ExperimentalTestApi::class)
class WholeWordsTest {
    @Test
    fun aLineThatEndsInsideAWordIsFound() {
        assertTrue(breaksAWord("Severance", listOf(8)))
        assertFalse(breaksAWord("Blade Runner 2049", listOf(6, 13)))
        assertFalse(breaksAWord("Spider-Man", listOf(7)), "a hyphen is a place to break")
        assertFalse(breaksAWord("千と千尋の神隠し", listOf(4)), "Japanese breaks between any two characters")
        assertFalse(breaksAWord("Severance", emptyList()))
    }

    @Test
    fun aTitleIsSetSmallerUntilItsLongestWordFits() = component(width = 360, height = 400, fontScale = 2f, content = {
        Text("Severance", Modifier.width(260.dp), style = LocalTypography.current.display, maxLines = 2, wholeWords = true)
    }) {
        val layouts = mutableListOf<TextLayoutResult>()
        onNodeWithText("Severance").fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(layouts)
        assertEquals(1, layouts.single().lineCount)
    }

    @Test
    fun aButtonGrowsWithItsWords() = component(width = 360, height = 400, fontScale = 2f, content = { Button("Play", {}, Modifier.testTag("button")) }) {
        val button = onNodeWithTag("button").fetchSemanticsNode().boundsInRoot
        val words = onNodeWithText("Play", useUnmergedTree = true).fetchSemanticsNode().boundsInRoot
        assertTrue(words.top - button.top >= 6f && button.bottom - words.bottom >= 6f, "the words $words in the button $button")
    }
}
