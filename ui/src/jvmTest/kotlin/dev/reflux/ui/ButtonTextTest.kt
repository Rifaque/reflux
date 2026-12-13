package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import dev.reflux.ui.components.buttonTextSizes
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** D-40: the words in a button grow step by step towards half its height, where they fit. */
@OptIn(ExperimentalTestApi::class)
class ButtonTextTest {
    @Test
    fun theStepsFollowTheButtonsHeight() {
        assertEquals(listOf(16f), buttonTextSizes(40f, 15f))
        assertEquals(listOf(16f, 17f, 18f), buttonTextSizes(48f, 15f))
        assertEquals(listOf(16f, 17f, 18f, 19f), buttonTextSizes(56f, 15f))
        // A button no taller than its words need keeps them as they are.
        assertEquals(emptyList(), buttonTextSizes(30f, 15f))
        for (height in listOf(40f, 48f, 56f)) assertTrue(buttonTextSizes(height, 15f).all { it <= height / 2f }, "never past half the height")
    }

    @Test
    fun aButtonsWordsAreLargerThanBodyTextWhereItIsTallEnough() = screen(populated(), width = 1440, height = 900) { app ->
        runOnIdle { app.navigator.open(Destination.Details(app.library.movies().first().item.id)) }
        await("the page") { saysAnywhere("Play") }
        val results = mutableListOf<TextLayoutResult>()
        onNodeWithText("Play").fetchSemanticsNode().config[SemanticsActions.GetTextLayoutResult].action!!.invoke(results)
        assertEquals(16f, results.single().layoutInput.style.fontSize.value, "a desk's 40 dp button: one step")
    }
}
