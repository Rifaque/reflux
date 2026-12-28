package dev.reflux.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import dev.reflux.design.Motion
import dev.reflux.ui.components.Button
import dev.reflux.ui.components.ConfirmCheck
import dev.reflux.ui.components.LoadingTiming
import dev.reflux.ui.components.ShimmerHost
import dev.reflux.ui.components.Skeleton
import dev.reflux.ui.components.TriggerOrigin
import dev.reflux.ui.components.bandCentre
import dev.reflux.ui.components.growsFrom
import dev.reflux.ui.components.growth
import dev.reflux.ui.components.originWithin
import dev.reflux.ui.components.unfoldedContent
import dev.reflux.ui.components.unfoldedWidth
import dev.reflux.ui.components.ConfirmStages
import dev.reflux.ui.state.AccessibilityPreferences
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration
import kotlin.time.Duration.Companion.seconds

/**
 * The pieces of Beta 4's interaction and motion work (UX-02, UX-05, UX-08, UX-11, UX-19): a placeholder's band, a confirmation drawn,
 * a panel's origin, a field unfolding, a wait's timing, and a disabled control's reason. The rules are plain functions, tested as
 * such; what is drawn is followed frame by frame.
 */
@OptIn(ExperimentalTestApi::class)
class MotionPiecesTest {
    // Origin ---------------------------------------------------------------------------------------

    @Test
    fun aPanelGrowsFromWhereItsTriggerIsOnIt() {
        val panel = Rect(100f, 100f, 300f, 200f)
        // Over its left end, above it: the top left.
        assertEquals(TransformOrigin(0f, 0f), originWithin(Rect(0f, 0f, 40f, 40f), panel))
        // Centred above it.
        assertEquals(TransformOrigin(0.5f, 0f), originWithin(Rect(180f, 40f, 220f, 80f), panel))
        // Level with it, at its right.
        assertEquals(TransformOrigin(1f, 0.5f), originWithin(Rect(380f, 130f, 420f, 170f), panel))
        // A sheet keeps its foot, and takes the trigger's place along it.
        assertEquals(TransformOrigin(0.25f, 1f), originWithin(Rect(130f, 0f, 170f, 40f), panel, bottomAnchored = true))
    }

    @Test
    fun withoutATriggerOrABoundsItGrowsFromItsMiddle() {
        assertEquals(TransformOrigin.Center, originWithin(null, Rect(0f, 0f, 10f, 10f)))
        assertEquals(TransformOrigin.Center, originWithin(Rect(0f, 0f, 1f, 1f), null))
        assertEquals(TransformOrigin.Center, originWithin(Rect(0f, 0f, 1f, 1f), Rect(5f, 5f, 5f, 5f)))
    }

    @Test
    fun aPanelStartsAtNineTenthsAndEndsWhole() {
        assertEquals(Motion.ORIGIN_FROM, growth(0f))
        assertEquals(1f, growth(1f))
        assertEquals(1f, growth(2f), "past the end is the end")
        assertTrue(growth(0.5f) in Motion.ORIGIN_FROM..1f)
    }

    @Test
    fun theControlActivatedLastIsKnownForAMomentOnly() {
        TriggerOrigin.clear()
        assertNull(TriggerOrigin.recent())
        val button = Rect(10f, 10f, 50f, 50f)
        TriggerOrigin.note(button)
        assertEquals(button, TriggerOrigin.recent(10.seconds))
        // B-359: however long the computer takes to draw what the press opened, that is still the press's.
        assertEquals(button, TriggerOrigin.recent(Duration.ZERO))
        TriggerOrigin.drawn(TriggerOrigin.presses)
        assertNull(TriggerOrigin.recent(Duration.ZERO), "a panel that opens later was not opened by it")
        TriggerOrigin.note(button)
        TriggerOrigin.drawn(TriggerOrigin.presses - 1)
        assertEquals(button, TriggerOrigin.recent(Duration.ZERO), "what an earlier press changed being drawn does not count for this one")
        TriggerOrigin.clear()
        assertNull(TriggerOrigin.recent(10.seconds))
    }

    /** A panel with a trigger on it is drawn smaller about the trigger's end of it as it arrives, and whole when it has. */
    @Test
    fun aPanelArrivesFromItsTriggerAndNotFromItsMiddle() {
        var shown by mutableStateOf(false)
        component(width = 400, height = 300, content = {
            Box(Modifier.size(400.dp, 300.dp).background(Color.Black).testTag("stage")) {
                if (shown) Box(Modifier.offset(100.dp, 100.dp).growsFrom(Rect(0f, 0f, 40f, 40f)).size(200.dp, 100.dp).background(Color.White))
            }
        }) {
            mainClock.autoAdvance = false
            runOnUiThread { shown = true }
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeByFrame()
            val early = lit(onNodeWithTag("stage").captureToImage().toPixelMap())
            mainClock.autoAdvance = true
            waitForIdle()
            val whole = lit(onNodeWithTag("stage").captureToImage().toPixelMap())
            assertEquals(100 to 100, whole.left to whole.top, "at rest it is where it was put")
            assertEquals(299 to 199, whole.right to whole.bottom)
            assertEquals(whole.left to whole.top, early.left to early.top, "the corner nearest its trigger stays")
            assertTrue(early.right < whole.right && early.bottom < whole.bottom, "the far corner comes out: $early then $whole")
        }
    }

    // A confirmation -------------------------------------------------------------------------------

    @Test
    fun theCircleClosesAndThenTheCheckDrawsItself() {
        fun at(p: Float) = ConfirmStages.of(p).let { it.circle to it.check }
        assertEquals(0f to 0f, at(0f))
        assertEquals(0.5f to 0f, at(0.25f))
        assertEquals(1f to 0f, at(Motion.CONFIRM_CIRCLE_SHARE))
        assertEquals(1f to 0.5f, at(0.75f))
        assertEquals(1f to 1f, at(1f))
        assertEquals(1f to 1f, at(3f))
    }

    @Test
    fun aCheckDrawsItselfAndWithMotionReducedIsThereAtOnce() {
        val settled = firstFramesOfACheck(reduced = false, settle = true)
        assertTrue(settled > 0, "a check is drawn")
        val early = firstFramesOfACheck(reduced = false, settle = false)
        assertTrue(early < settled, "it was drawn part by part: $early of $settled")
        assertEquals(settled, firstFramesOfACheck(reduced = true, settle = false), "with motion reduced it is whole from the first frame")
    }

    /** How many pixels of a check are lit in its first frames, or once it has had its time. */
    private fun firstFramesOfACheck(reduced: Boolean, settle: Boolean): Int {
        val platform = FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = reduced) }
        var shown by mutableStateOf(false)
        var count = 0
        component(platform, width = 100, height = 100, content = {
            Box(Modifier.background(Color.Black).testTag("check")) { if (shown) ConfirmCheck(size = 48.dp, tint = Color.White) }
        }) {
            mainClock.autoAdvance = false
            runOnUiThread { shown = true }
            mainClock.advanceTimeByFrame()
            if (settle) mainClock.advanceTimeBy(Motion.confirm.durationMs + 100L)
            count = litCount(onNodeWithTag("check").captureToImage().toPixelMap())
        }
        return count
    }

    // Placeholders ---------------------------------------------------------------------------------

    @Test
    fun theBandEntersBeforeTheStartAndLeavesAfterTheEnd() {
        assertTrue(bandCentre(0f) < 0f, "not yet over the placeholder")
        assertTrue(bandCentre(1f) > 1f, "gone past it")
        assertTrue(bandCentre(0.5f) in 0.3f..0.7f)
        assertEquals(bandCentre(0f), bandCentre(-1f))
    }

    @Test
    fun aPlaceholderIsLitByAMovingBandAndStillWithMotionReduced() {
        fun frames(reduced: Boolean): Pair<List<Float>, List<Float>> {
            var first: List<Float> = emptyList()
            var later: List<Float> = emptyList()
            val platform = FakePlatform().apply { accessibility = AccessibilityPreferences(reduceMotion = reduced) }
            var on by mutableStateOf(false)
            component(platform, width = 200, height = 40, content = {
                Box(Modifier.background(Color.Black).testTag("band")) {
                    if (on) ShimmerHost { Skeleton(RoundedCornerShape(0.dp), Modifier.size(200.dp, 40.dp)) }
                }
            }) {
                mainClock.autoAdvance = false
                runOnUiThread { on = true }
                mainClock.advanceTimeByFrame()
                first = row(onNodeWithTag("band").captureToImage().toPixelMap())
                mainClock.advanceTimeBy(Motion.SHIMMER_LAP_MS / 2L)
                later = row(onNodeWithTag("band").captureToImage().toPixelMap())
            }
            return first to later
        }
        val (moving, movedOn) = frames(reduced = false)
        assertNotEquals(moving, movedOn, "the band has moved along the placeholder")
        val (still, stillLater) = frames(reduced = true)
        assertEquals(still, stillLater, "with motion reduced nothing passes over it")
        assertTrue(still.all { it > 0f }, "the place itself is there: it is lit, not empty")
    }

    // A wait ---------------------------------------------------------------------------------------

    @Test
    fun aShortLoadShowsNothingAndALongOneIsKeptOnceShown() {
        val timing = LoadingTiming()
        assertEquals(150L, timing.showAfterMs)
        assertEquals(300L, timing.keepMs)
        // Over in 100 ms: never shown, at any moment.
        for (t in 0L..1_000L step 10) assertFalse(timing.shownAt(t, endedAtMs = 100), "a 100 ms load, at $t")
        assertEquals(100L, timing.contentFrom(100))
        // Over in 200 ms: shown from 150, and kept until 450 although the load ended at 200.
        assertFalse(timing.shownAt(149, endedAtMs = 200))
        assertTrue(timing.shownAt(150, endedAtMs = 200))
        assertTrue(timing.shownAt(449, endedAtMs = 200))
        assertFalse(timing.shownAt(450, endedAtMs = 200))
        assertEquals(450L, timing.contentFrom(200))
        // Over in a second: shown while it lasts, and the content at once.
        assertTrue(timing.shownAt(999, endedAtMs = 1_000))
        assertFalse(timing.shownAt(1_000, endedAtMs = 1_000))
        assertEquals(1_000L, timing.contentFrom(1_000))
        // Not over: shown from 150.
        assertFalse(timing.shownAt(149, endedAtMs = null))
        assertTrue(timing.shownAt(60_000, endedAtMs = null))
    }

    // A field that unfolds --------------------------------------------------------------------------

    @Test
    fun aFieldGrowsFromItsIconToItsOwnWidth() {
        assertEquals(56, unfoldedWidth(0f, 56, 400))
        assertEquals(228, unfoldedWidth(0.5f, 56, 400))
        assertEquals(400, unfoldedWidth(1f, 56, 400))
        assertEquals(400, unfoldedWidth(3f, 56, 400))
        assertEquals(0f, unfoldedContent(0f))
        assertEquals(0f, unfoldedContent(0.15f), "nothing inside while it is no wider than its icon")
        assertEquals(1f, unfoldedContent(1f))
        assertTrue(unfoldedContent(0.7f) in 0.01f..0.99f)
    }

    // A disabled control ----------------------------------------------------------------------------

    @Test
    fun aDisabledButtonSaysWhyToAScreenReader() {
        component(content = {
            Button("Play", {}, Modifier.testTag("off"), enabled = false, disabledReason = "Connect a source first")
            Box(Modifier.offset(0.dp, 100.dp)) { Button("Play", {}, Modifier.testTag("on"), disabledReason = "Not shown while it works") }
            Box(Modifier.offset(0.dp, 200.dp)) { Button("Play", {}, Modifier.testTag("plain"), enabled = false) }
        }) {
            onNodeWithTag("off").assert(isNotEnabled())
            assertEquals("Connect a source first", onNodeWithTag("off").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
            assertNull(onNodeWithTag("on").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription), "a reason is for a control that cannot be used")
            assertNull(onNodeWithTag("plain").fetchSemanticsNode().config.getOrNull(SemanticsProperties.StateDescription))
        }
    }

    // Reading pixels --------------------------------------------------------------------------------

    private class Lit(val left: Int, val top: Int, val right: Int, val bottom: Int) {
        override fun toString() = "($left,$top)-($right,$bottom)"
    }

    private fun lit(map: PixelMap): Lit {
        var left = Int.MAX_VALUE
        var top = Int.MAX_VALUE
        var right = -1
        var bottom = -1
        for (y in 0 until map.height) for (x in 0 until map.width) if (map[x, y].red > 0.5f) {
            left = minOf(left, x); right = maxOf(right, x); top = minOf(top, y); bottom = maxOf(bottom, y)
        }
        return Lit(left, top, right, bottom)
    }

    private fun litCount(map: PixelMap): Int = (0 until map.height).sumOf { y -> (0 until map.width).count { x -> map[x, y].red > 0.4f } }

    /** The red of every tenth pixel across the middle row: how lit the placeholder is along its length. */
    private fun row(map: PixelMap): List<Float> = (0 until map.width step 10).map { map[it, map.height / 2].red }
}
