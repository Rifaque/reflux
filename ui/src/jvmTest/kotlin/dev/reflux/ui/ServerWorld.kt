package dev.reflux.ui

import dev.reflux.core.identify.ParsedKind
import dev.reflux.core.identify.ParsedMedia
import dev.reflux.core.model.Availability
import dev.reflux.core.model.StableIds
import dev.reflux.core.playback.Container
import dev.reflux.core.playback.StreamInfo
import dev.reflux.core.source.CatalogCollection
import dev.reflux.core.source.CatalogEntry
import dev.reflux.core.source.CatalogVersion
import dev.reflux.core.source.CollectionSource
import dev.reflux.core.source.PlaybackTarget
import dev.reflux.core.source.SourceCapability
import dev.reflux.core.source.SourceDescriptor
import dev.reflux.core.source.SourceLocality
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.runBlocking

/** A Jellyfin server called "Living Room" with copies of some of the folder's films, and the collections [boxes] of them. */
internal class ServerWithCollections(private val films: Map<String, Int>, private val boxes: List<Pair<String, List<String>>>) : CollectionSource {
    override val descriptor = SourceDescriptor(
        StableIds.sourceId("test", "living-room"), "jellyfin", "Living Room", SourceLocality.LOCAL_NETWORK, setOf(SourceCapability.PROVIDES_CATALOG),
    )
    override suspend fun availability() = Availability.AVAILABLE
    override suspend fun playbackTarget(path: String) = PlaybackTarget("test://$path")
    override fun catalog(): Flow<CatalogEntry> = films.map { (title, year) ->
        CatalogEntry(
            ParsedMedia(ParsedKind.MOVIE, title, year), listOf(CatalogVersion("items/$title", 1, 1, StreamInfo(Container.MATROSKA))),
            collectionKeys = listOf(title),
        )
    }.asFlow()
    override fun collections(): Flow<CatalogCollection> = boxes.map { (name, members) -> CatalogCollection(name, name, members) }.asFlow()
}

/** Connects a server with [boxes] to the world and reads it. */
internal fun TestWorld.withServer(vararg boxes: Pair<String, List<String>>): TestWorld = also {
    val server = ServerWithCollections(mapOf("Dune" to 2021, "Heat" to 1995, "Arrival" to 2016, "Alien" to 1979), boxes.toList())
    library.addSource(server, "test")
    registry.register(server)
    runBlocking { pipeline.refresh(server.descriptor.id) }
}
