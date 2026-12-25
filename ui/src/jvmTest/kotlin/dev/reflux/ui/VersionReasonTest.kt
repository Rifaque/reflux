package dev.reflux.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.text.TextLayoutResult
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoDecoderSupport
import dev.reflux.ui.state.Destination
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** B-286: why a version cannot be played on this device is read whole, on a phone too, where it was the part cut off. */
@OptIn(ExperimentalTestApi::class)
class VersionReasonTest {
    @Test
    fun whyAVersionCannotBePlayedIsReadWhole() {
        val world = populated()
        val withoutHevc = testDevice.copy(videoDecoders = listOf(VideoDecoderSupport(VideoCodec.H264, 3840, 2160, 8, hardware = true)))
        for ((width, height) in listOf(360 to 760, 412 to 915, 1440 to 900)) {
            screen(world, FakePlatform().apply { device = withoutHevc }, width = width, height = height) { app ->
                runOnIdle { app.navigator.open(Destination.Details(world.movie("Heat").item.id)) }
                await("the page") { onAllNodes(hasScrollToNodeAction()).fetchSemanticsNodes().isNotEmpty() && saysAnywhere("Heat") }
                val reason = hasText("This video format can't be played on this device", substring = true)
                onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(hasText("Versions"))
                await("the reason") { onAllNodes(reason, useUnmergedTree = true).fetchSemanticsNodes().isNotEmpty() }
                runCatching { onAllNodes(hasScrollToNodeAction())[0].performScrollToNode(reason) }
                waitForIdle()
                val nodes = onAllNodes(reason, useUnmergedTree = true).fetchSemanticsNodes()
                val read = nodes.mapNotNull { node ->
                    val layouts = mutableListOf<TextLayoutResult>()
                    node.config.getOrElseNullable(SemanticsActions.GetTextLayoutResult) { null }?.action?.invoke(layouts)
                    layouts.firstOrNull()
                }
                assertTrue(read.isNotEmpty())
                save("version-reason-$width")
                // The last line ends with the text's last character, none is shortened, and all of its height is drawn.
                read.forEach {
                    val said = "at $width: '${it.layoutInput.text}', ${it.lineCount} lines, ${it.size} of ${it.multiParagraph.width} x ${it.multiParagraph.height}"
                    assertFalse((0 until it.lineCount).any(it::isLineEllipsized), "shortened $said")
                    assertEquals(it.layoutInput.text.length, it.getLineEnd(it.lineCount - 1), said)
                    assertFalse(it.didOverflowHeight, "cut off $said")
                    assertTrue((0 until it.lineCount).all { line -> it.getLineRight(line) <= it.size.width + 1f }, "past its edge $said")
                }
            }
        }
    }
}
