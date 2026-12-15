package dev.reflux.ui

import androidx.compose.ui.test.DesktopComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import dev.reflux.ui.state.Destination
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class DamagedFolder : CatalogSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("damaged", "x"), "damaged", "Old drive", SourceLocality.DEVICE, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("file:///$path")
    override fun catalog(): Flow<CatalogEntry> = flowOf(
        CatalogEntry(ParsedMedia(ParsedKind.MOVIE, "Kept Film", 1999), listOf(CatalogVersion("kept", 1, 1, StreamInfo(Container.MATROSKA)))),
    )
}

/** B-196: a stored source that cannot be made at start is listed as not available, with its works kept and the usual ways out. */
@OptIn(ExperimentalTestApi::class)
class SourceLeftOutUiTest {
    private fun DesktopComposeUiTest.shows(text: String) = onAllNodesWithText(text, substring = true).fetchSemanticsNodes().isNotEmpty()

    @Test
    fun aSourceThatCouldNotBeMadeIsListedAsAwayWithItsWorksKept() {
        val world = TestWorld(metadata = false)
        val damaged = DamagedFolder()
        runBlocking {
            world.library.addSource(damaged, "damaged-settings")
            world.library.scan(damaged)
        }
        world.factories["local"] = { world.source }
        world.factories["damaged"] = { throw IllegalArgumentException("Invalid URI") }
        world.library.leaveAway(world.registry.load(world.library.sources()))
        screen(world) { app ->
            // Home is up with the kept work. (Recently Added waits for dates that say something; one scan dates every work alike.)
            awaitText("Kept Film")
            runOnIdle { app.navigator.open(Destination.Sources) }
            awaitText("Old drive")
            await("it to be said away") { shows("Not connected") }
            assertEquals(Availability.UNAVAILABLE, world.library.source(damaged.descriptor.id)!!.availability)
            assertTrue(world.library.movies().any { it.item.title == "Kept Film" }, "its works stay in the library")
            onNodeWithText("Old drive").performClick()
            await("the reason") { shows("saved settings") }
            assertTrue(onAllNodesWithContentDescription("Try again Old drive").fetchSemanticsNodes().isNotEmpty(), "Try again is offered")
            assertTrue(onAllNodesWithContentDescription("Remove Old drive", substring = true).fetchSemanticsNodes().isNotEmpty() || shows("Remove"), "Remove is offered")
            save("source-left-out")
        }
    }
}
