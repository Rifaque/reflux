package dev.reflux.library

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.playback.VideoCodec
import dev.reflux.core.playback.VideoStream
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogSource
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.MediaSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** A folder-like source with one film, made from `config` as its name. */
private class StoredFolder(val name: String) : CatalogSource {
    override val descriptor = SourceDescriptor(StableIds.sourceId("shelf", name), "shelf", name, SourceLocality.DEVICE, setOf(SourceCapability.PROVIDES_CATALOG))
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("file:///$name/$path")
    override fun catalog(): Flow<CatalogEntry> = listOf(
        CatalogEntry(ParsedMedia(ParsedKind.MOVIE, "Film of $name", 2000), listOf(CatalogVersion("$name/film", 1, 1, StreamInfo(Container.MATROSKA, VideoStream(VideoCodec.H264, height = 1080))))),
    ).asFlow()
}

/** B-196: one stored source that cannot be made does not keep the others, or the library, from opening. */
class SourceRegistryLoadTest {
    private val library = Library(testDatabase()) { 1_790_000_000_000L }
    private val reports = mutableListOf<String>()

    private fun registry(factory: (SourceRecord) -> MediaSource?) = SourceRegistry(mapOf("shelf" to factory))

    private fun stored(name: String, config: String = name): SourceRecord {
        val shelf = StoredFolder(name)
        library.addSource(shelf, config)
        return assertNotNull(library.source(shelf.descriptor.id))
    }

    @Test
    fun aSourceThatCannotBeMadeIsLeftOutAndTheOthersOpen() = runTest {
        val good = stored("good")
        val bad = stored("bad", config = "content://secret-host/Invalid URI")
        library.scan(StoredFolder("bad"))
        val registry = registry { record -> if (record.config.startsWith("content:")) throw IllegalArgumentException("Invalid URI: ${record.config}") else StoredFolder(record.config) }
        val unmade = registry.load(library.sources()) { reports += it }
        assertEquals(listOf(bad.id), unmade)
        assertNotNull(registry.resolve(good.id))
        assertNull(registry.resolve(bad.id))
        assertEquals(1, reports.size)
        assertTrue("shelf" in reports.single() && "IllegalArgumentException" in reports.single(), reports.single())
        assertTrue("secret-host" !in reports.single() && "bad" !in reports.single(), "neither an address nor a name is logged: ${reports.single()}")
        assertEquals(1, library.sourceContents(bad.id).movies, "what it holds stays in the library")
    }

    @Test
    fun aRecordWithoutItsSettingsIsLeftOutToo() {
        val damaged = stored("damaged")
        val registry = registry { null }
        assertEquals(listOf(damaged.id), registry.load(library.sources()) { reports += it })
        assertNull(registry.resolve(damaged.id))
        assertEquals(1, reports.size)
    }

    @Test
    fun aSourceLeftOutIsShownAsAwayAndKeepsItsWorks() = runTest {
        val bad = stored("bad")
        library.scan(StoredFolder("bad"))
        assertEquals(Availability.AVAILABLE, library.source(bad.id)!!.availability)
        val registry = registry { throw IllegalStateException("broken") }
        library.leaveAway(registry.load(library.sources()))
        assertEquals(Availability.UNAVAILABLE, library.source(bad.id)!!.availability)
        assertEquals(1, library.sourceContents(bad.id).movies)
        library.forgetUnavailable { registry.resolve(it) != null }
        assertEquals(Availability.UNAVAILABLE, library.source(bad.id)!!.availability, "no check could say otherwise, so it stays away")
    }

    @Test
    fun cancellationStillPasses() {
        stored("one")
        val registry = registry { throw CancellationException("stop") }
        assertFailsWith<CancellationException> { registry.load(library.sources()) }
    }
}

class SourceRegistryRetryTest {
    private val library = Library(testDatabase()) { 1_790_000_000_000L }

    @Test
    fun tryAgainMakesASourceThatCouldNotBeMadeAtStartOnceItCanBe() = runTest {
        val folder = StoredFolder("late")
        library.addSource(folder, "late")
        var broken = true
        val registry = SourceRegistry(mapOf("shelf" to { record -> if (broken) throw IllegalStateException("not yet") else StoredFolder(record.config) }))
        library.leaveAway(registry.load(library.sources()))
        val pipeline = LibraryPipeline(library, registry)
        pipeline.refresh(folder.descriptor.id)
        assertNull(registry.resolve(folder.descriptor.id), "still cannot be made")
        assertEquals(Availability.UNAVAILABLE, library.source(folder.descriptor.id)!!.availability)
        broken = false
        pipeline.refresh(folder.descriptor.id)
        assertNotNull(registry.resolve(folder.descriptor.id))
        assertEquals(Availability.AVAILABLE, library.source(folder.descriptor.id)!!.availability)
        assertEquals(1, library.sourceContents(folder.descriptor.id).movies)
    }
}
