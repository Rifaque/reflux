package dev.reflux.ui

import androidx.compose.ui.test.ExperimentalTestApi
import dev.reflux.core.model.Availability
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.runBlocking
import kotlin.test.Test

/** Details pages at the six review sizes and at 200 % text, saved as `review-details-<page>-<size>[-text].png` where screenshots are asked for. */
@OptIn(ExperimentalTestApi::class)
class DetailsRenderTest {
    private fun pages(name: String, size: ReviewSize, fontScale: Float, world: TestWorld, open: (dev.reflux.ui.state.AppState) -> Destination.Details, ready: String) {
        val platform = FakePlatform(television = size.television)
        screen(world, platform, width = (size.width * size.density).toInt(), height = (size.height * size.density).toInt(), density = size.density, fontScale = fontScale) { app ->
            runOnIdle { app.navigator.open(open(app)) }
            await("the page") { onAllNodes(androidx.compose.ui.test.hasText(ready, substring = true)).fetchSemanticsNodes().isNotEmpty() }
            waitForIdle()
            save("review-details-$name-${size.name.lowercase()}" + if (fontScale > 1f) "-text" else "")
        }
    }

    @Test
    fun filmShowAndAwayAtEverySize() {
        for (scale in listOf(1f, 2f)) for (size in ReviewSize.entries) {
            val world = populated()
            pages("film", size, scale, world, { Destination.Details(world.movie("Heat").item.id) }, "Heat")
            pages("show", size, scale, world, { Destination.Details(world.show("Breaking Bad").item.id) }, "Breaking Bad")
            val gone = populated()
            val away = object : MediaSource {
                override val descriptor = gone.source.descriptor
                override suspend fun availability() = Availability.UNAVAILABLE
                override suspend fun playbackTarget(path: String) = PlaybackTarget(path)
            }
            runBlocking { gone.library.refreshAvailability(away) }
            pages("away", size, scale, gone, { Destination.Details(gone.movie("Heat").item.id) }, "Heat")
        }
    }

    @Test
    fun twentySeasonsWithLongTitlesAtEverySize() {
        for (scale in listOf(1f, 2f)) for (size in ReviewSize.entries) {
            val world = TestWorld(metadata = false).also {
                for (season in 1..20) for (episode in 1..(if (season == 1) 12 else 2)) it.file("The Extraordinarily Long Titled Documentary Series About Everything/Season $season/The.Extraordinarily.Long.Titled.Documentary.Series.About.Everything.S%02dE%02d.An.Equally.Long.Episode.Name.That.Goes.On.mkv".format(season, episode))
                runBlocking { it.pipeline.refresh() }
            }
            pages("long", size, scale, world, { Destination.Details(world.library.shows().single().item.id, season = 18) }, "Extraordinarily")
        }
    }
}
