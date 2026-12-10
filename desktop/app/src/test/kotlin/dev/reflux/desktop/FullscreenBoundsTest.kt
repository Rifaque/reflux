package dev.reflux.desktop

import java.awt.Insets
import java.awt.Rectangle
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** B-167: a full-screen window whose toolkit insets are stale is given bounds whose content area is the whole screen. */
class FullscreenBoundsTest {
    private val screen = Rectangle(0, 0, 1280, 800)

    @Test
    fun staleInsetsAreCompensatedSoTheContentFillsTheScreen() {
        val insets = Insets(25, 5, 5, 5)
        val bounds = fullscreenBoundsFor(screen, screen, insets)!!
        assertEquals(Rectangle(-5, -25, 1290, 830), bounds)
        assertEquals(screen, Rectangle(bounds.x + insets.left, bounds.y + insets.top, bounds.width - insets.left - insets.right, bounds.height - insets.top - insets.bottom))
    }

    @Test
    fun aWindowWithoutInsetsIsLeftAlone() {
        assertNull(fullscreenBoundsFor(screen, screen, Insets(0, 0, 0, 0)))
    }

    @Test
    fun aWindowNotAtTheScreensSizeIsLeftAlone() {
        assertNull(fullscreenBoundsFor(Rectangle(-5, -25, 1290, 830), screen, Insets(25, 5, 5, 5)))
        assertNull(fullscreenBoundsFor(Rectangle(100, 100, 900, 600), screen, Insets(25, 5, 5, 5)))
    }

    @Test
    fun aScreenNotAtTheOriginIsHandled() {
        val second = Rectangle(1920, 0, 1280, 800)
        assertEquals(Rectangle(1915, -25, 1290, 830), fullscreenBoundsFor(second, second, Insets(25, 5, 5, 5)))
    }
}
