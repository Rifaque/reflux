package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import dev.reflux.ui.state.AppState
import kotlin.test.Test
import kotlin.test.assertTrue

/** B-330: the hero's buttons and its way through the suggestions stand on one line, and never on each other. */
@OptIn(ExperimentalTestApi::class)
class HeroControlsFitTest {
    private fun DesktopComposeUiTest.everySize(app: AppState, name: String) {
        awaitText("Recently Added")
        for (scale in app.uiScales) {
            runOnIdle { app.setUiScale(scale) }
            mainClock.advanceTimeBy(1_000)
            waitForIdle()
            // The strip has two forms, and only the one that fits is placed: the other may still be there from the size before.
            val arrow = onAllNodes(hasContentDescription("Previous suggestion")).fetchSemanticsNodes().singleOrNull { node -> generateSequence(node.layoutInfo) { it.parentInfo }.all { it.isPlaced } }?.boundsInRoot ?: continue
            val button = onAllNodes(hasText("Details"))[0].fetchSemanticsNode().boundsInRoot
            save("hero-$name-$scale")
            assertTrue(button.right <= arrow.left || button.bottom <= arrow.top, "$name at $scale: $button and $arrow")
        }
    }

    @Test
    fun onATelevision() = television(populated(), FakePlatform(television = true)) { app -> everySize(app, "TV") }

    @Test
    fun onADesktopAndATablet() {
        for ((width, height) in listOf(1200 to 760, 800 to 1280, 700 to 900)) screen(populated(), width = width, height = height) { app -> everySize(app, "$width") }
    }
}
