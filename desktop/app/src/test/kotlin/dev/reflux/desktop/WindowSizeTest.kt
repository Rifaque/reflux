package dev.reflux.desktop

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** B-150: Reflux's first window fits the work area on every system, so its title bar is on the screen. */
class WindowSizeTest {
    private val wanted = 1360f to 860f

    @Test
    fun onAScreenWithRoomTheWindowIsTheSizeAskedFor() {
        assertEquals(DpSize(1360.dp, 860.dp), windowSize(wanted.first, wanted.second, extra = 1f, screen = DpSize(1920.dp, 1032.dp)))
        assertEquals(DpSize(1360.dp, 860.dp), windowSize(wanted.first, wanted.second, extra = 1f, screen = null), "no screen known: as asked")
    }

    @Test
    fun withoutAnyScaleOfReflux_sOwnTheWindowStillFitsTheWorkArea() {
        // The Windows cases of B-150, in the screen's device-independent units, less a 48-unit taskbar.
        val laptop = DpSize(1366.dp, 720.dp) // 1366 x 768 at 100 %
        val at125 = DpSize(1536.dp, 816.dp) // 1920 x 1080 at 125 %
        val at150 = DpSize(1280.dp, 672.dp) // 1920 x 1080 at 150 %
        val vm = DpSize(1024.dp, 720.dp) // the QA VM's 1024 x 768
        for (screen in listOf(laptop, at125, at150, vm)) {
            val size = windowSize(wanted.first, wanted.second, extra = 1f, screen = screen)
            assertTrue(size.width <= screen.width && size.height <= screen.height, "$size fits $screen")
            assertEquals(screen.height.value * 0.9f, size.height.value, "$screen: nine tenths of its height")
        }
    }

    @Test
    fun linuxsScaleIsAppliedThenBounded() {
        assertEquals(DpSize(2040.dp, 1290.dp), windowSize(wanted.first, wanted.second, extra = 1.5f, screen = DpSize(3840.dp, 2100.dp)))
        assertEquals(DpSize(1728.dp, 972.dp), windowSize(wanted.first, wanted.second, extra = 1.5f, screen = DpSize(1920.dp, 1080.dp)))
    }
}
