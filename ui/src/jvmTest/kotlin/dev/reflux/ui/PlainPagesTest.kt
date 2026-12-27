package dev.reflux.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.design.AdaptiveLayout
import dev.reflux.ui.state.AccessibilityPreferences
import dev.reflux.ui.state.AppState
import dev.reflux.ui.state.Destination
import dev.reflux.ui.theme.RefluxColors
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** UX-28, D-51: pages with lists stand on one even background; the quiet light stays where there is nothing else. */
@OptIn(ExperimentalTestApi::class)
class PlainPagesTest {
    private fun DesktopComposeUiTest.pixels(): PixelMap = captureToImage().toPixelMap()

    /**
     * Where a page draws nothing: down the window's right edge, and along its top, where the light was strongest. One step of
     * 255 is allowed for rounding: a television's scrolled page passes under a fade of the background's own colour.
     */
    private fun assertEven(where: String, pixels: PixelMap) {
        val ground = RefluxColors.background
        fun off(c: Color) = maxOf(abs(c.red - ground.red), abs(c.green - ground.green), abs(c.blue - ground.blue)) * 255
        val edge = (0 until pixels.height).map { pixels[pixels.width - 2, it] }
        val top = (pixels.width / 3 until pixels.width).map { pixels[it, 1] }
        val worst = (edge + top).maxBy(::off)
        assertTrue(off(worst) < 1.5f, "$where is not on one even background: $worst")
    }

    /** Each page, the way to it, and words it has only once its content is there. */
    private fun pages(): List<Triple<String, String, (AppState) -> Unit>> = listOf(
        Triple("downloads", "Downloads", { it.go(Destination.Downloads) }),
        Triple("settings", "Search settings", { it.go(Destination.Settings) }),
        Triple("profiles", "Watching now", { it.go(Destination.Profiles) }),
        Triple("sources", "Add media", { it.go(Destination.Sources) }),
        Triple("about", "Help and feedback", { it.navigator.open(Destination.SettingsPage(dev.reflux.ui.state.SettingsCategory.ABOUT)) }),
    )

    @Test
    fun theReviewSizesAreLaidOutAsTheyAreCalled() {
        for (size in ReviewSize.entries) assertEquals(size.form, AdaptiveLayout.formFactor(size.width.toFloat(), size.height.toFloat(), size.television), "$size")
    }

    @Test
    fun aPageWithAListHasOneBackgroundFromTopToBottom() {
        for (size in ReviewSize.entries) {
            val downloads = DownloadsWorld()
            screen(downloads.world, if (size.television) downloads.tvPlatform() else downloads.platform, width = size.width, height = size.height, density = size.density) { app ->
                with(downloads) { begin(app) }
                kotlinx.coroutines.runBlocking {
                    with(downloads.offline) {
                        enqueue(planFor(listOf(downloads.ronin)))
                        enqueue(planFor(listOf(downloads.episode(1, 1))))
                    }
                }
                for ((name, words, open) in pages()) {
                    runOnIdle { open(app) }
                    if (name == "downloads") awaitText("Ronin") else awaitText(words)
                    waitForIdle()
                    save("plain-$name-${size.name.lowercase()}")
                    assertEven("$name at $size", pixels())
                }
            }
        }
    }

    @Test
    fun withMoreContrastTheGroundIsAsEven() {
        val downloads = DownloadsWorld()
        downloads.platform.accessibility = AccessibilityPreferences(highContrast = true)
        screen(downloads.world, downloads.platform) { app ->
            with(downloads) { begin(app) }
            for ((name, words, open) in pages()) {
                runOnIdle { open(app) }
                awaitText(words)
                waitForIdle()
                assertEven(name, pixels())
            }
        }
    }

    @Test
    fun theFirstRunKeepsItsLight() = screen(TestWorld().also { it.library.removeSource(it.source.descriptor.id) }) { _ ->
        awaitText("Point Reflux at your media")
        val top = pixels().let { it[it.width / 2, 2] }
        assertTrue(top != RefluxColors.background && top.red - RefluxColors.background.red > 0.03f, "the light from above is there: $top")
    }
}
