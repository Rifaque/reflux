package dev.reflux.core.source

/**
 * What a source can say, cheaply, about whether anything moved since it was last read (BG-06): a server's count of items saved
 * since a time, a folder's own time, a counter. The answer is a hint to read or not to read; a source that never gives a
 * different one is still read now and then ([dev.reflux.library.MonitorPolicy]).
 */
interface ChangeSignalSource : MediaSource {
    /** The source's answer, given the [watermark] it gave last time (null the first time). One cheap request; never a full read. */
    suspend fun changeSignal(watermark: String?): ChangeSignal
}

sealed interface ChangeSignal {
    /** Nothing moved since the watermark. */
    data object Unchanged : ChangeSignal

    /** Something moved: read, and keep [watermark] for next time. */
    data class Changed(val watermark: String?) : ChangeSignal

    /** The signal could not be asked or cannot be relied on this time: the source is read whole, at the slower pace. */
    data object Unknown : ChangeSignal
}
