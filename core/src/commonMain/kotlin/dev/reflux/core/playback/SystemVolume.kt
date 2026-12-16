package dev.reflux.core.playback

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/** The operating system's master output volume as one reading: [level] from 0 to 100, and whether it is muted. */
data class MasterVolume(val level: Int, val muted: Boolean) {
    init {
        require(level in 0..100) { "A volume is from 0 to 100, not $level" }
    }
}

/**
 * The operating system's master volume, on a desktop where Reflux's volume is that volume (PLAY-17, D-58): what Reflux
 * sets is what every application plays at, and a change made anywhere else (the keyboard's volume keys, the system's
 * own controls, another application) is seen here.
 *
 * - [volume] is the master volume now, or null while it cannot be reached (no sound service, no output device). A
 *   reading that comes back after null is the volume of whatever output is the default by then.
 * - [outsideChanges] gives each change not made through this object, and a change of the default output device (its
 *   volume is then the new device's). A change made by [setLevel] or [setMuted] is never given there, however late the
 *   system reports it, and an older report of Reflux's own writing never replaces a newer one in [volume], so a drag
 *   does not jump back.
 * - [setLevel] and [setMuted] write the master volume; they never throw, and do nothing while [volume] is null. Nothing
 *   is ever written except by those two, which only the viewer's actions call: Reflux does not restore a volume when it
 *   closes, and never writes on receiving a change.
 */
interface SystemVolume : AutoCloseable {
    val volume: StateFlow<MasterVolume?>
    val outsideChanges: Flow<MasterVolume>

    fun setLevel(level: Int)

    fun setMuted(muted: Boolean)

    /** Stops following the system; [volume] keeps its last reading. */
    override fun close()
}
