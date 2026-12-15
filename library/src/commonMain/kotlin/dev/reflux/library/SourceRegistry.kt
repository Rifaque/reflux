package dev.reflux.library

import dev.reflux.core.model.SourceId
import dev.reflux.core.source.MediaSource
import kotlinx.coroutines.CancellationException
import kotlin.concurrent.Volatile

/**
 * Live source adapters, recreated from persisted [SourceRecord]s by per-type factories supplied by the
 * platform shell (e.g. `local` → a folder adapter on desktop, a Storage Access Framework adapter on Android).
 *
 * An adapter that is replaced or removed is closed if it holds anything open (a share's connection).
 */
class SourceRegistry(private val factories: Map<String, (SourceRecord) -> MediaSource?>) {
    @Volatile
    private var sources: Map<SourceId, MediaSource> = emptyMap()

    /**
     * Recreates adapters for [records]; records of unknown types are skipped (the library keeps their data).
     *
     * One record that cannot be made (its folder's address no longer parses, its settings are damaged) is left out and the
     * others are made, so that it does not keep the library from opening (B-196). Those left out are returned, to be shown as
     * away ([Library.leaveAway]); what they hold stays in the library. [report] is told what kind of source and what kind of
     * error, never an address or a name.
     */
    fun load(records: List<SourceRecord>, report: (String) -> Unit = {}): List<SourceId> {
        val previous = sources
        val unmade = mutableListOf<SourceId>()
        sources = records.mapNotNull { record ->
            val factory = factories[record.type] ?: return@mapNotNull null
            var failed = false
            val source = try {
                factory(record)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                failed = true
                report("A stored ${record.type} source could not be made (${e::class.simpleName}); it is left out and shown as not available")
                null
            }
            if (source == null) {
                if (!failed) report("A stored ${record.type} source has no usable settings; it is left out and shown as not available")
                unmade += record.id
                null
            } else {
                record.id to source
            }
        }.toMap()
        previous.values.filter { old -> sources.values.none { it === old } }.forEach(::close)
        return unmade
    }

    /** Recreates the adapter for [record], after its configuration changed. */
    fun reload(record: SourceRecord) {
        factories[record.type]?.invoke(record)?.let(::register)
    }

    /**
     * Makes the adapter of [record] again, as Try again asks for one that could not be made at start (B-196); null if it still cannot
     * be. [report] is told, as at [load], only the kind of source and the kind of error.
     */
    fun retry(record: SourceRecord, report: (String) -> Unit = {}): MediaSource? {
        val source = try {
            factories[record.type]?.invoke(record)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            report("A stored ${record.type} source still could not be made (${e::class.simpleName})")
            null
        }
        return source?.also(::register)
    }

    fun register(source: MediaSource) {
        val previous = sources[source.descriptor.id]
        sources = sources + (source.descriptor.id to source)
        if (previous != null && previous !== source) close(previous)
    }

    fun unregister(id: SourceId) {
        val previous = sources[id]
        sources = sources - id
        previous?.let(::close)
    }

    fun resolve(id: SourceId): MediaSource? = sources[id]

    fun all(): List<MediaSource> = sources.values.toList()

    private fun close(source: MediaSource) {
        (source as? AutoCloseable)?.let { runCatching { it.close() } }
    }
}
