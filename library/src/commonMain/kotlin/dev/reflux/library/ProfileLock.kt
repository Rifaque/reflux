package dev.reflux.library

// When a profile with a PIN asks for it again (PROF-07): after the idle time the profile's owner chose, and, if they chose it, whenever
// Reflux is left. Kept per profile, with the PIN's own rules in `PinPolicy`. A lock never interrupts what plays.

/** How long a profile may sit unused before its PIN is asked again. */
enum class IdleLock(val key: String, val minutes: Int?) {
    NEVER("never", null),
    ONE_MINUTE("1", 1),
    FIVE_MINUTES("5", 5),
    FIFTEEN_MINUTES("15", 15),
    THIRTY_MINUTES("30", 30),
    ;

    val milliseconds: Long? get() = minutes?.let { it * 60_000L }

    companion object {
        /** What a profile has until its owner chooses: fifteen minutes. */
        val DEFAULT = FIFTEEN_MINUTES
    }
}

private const val IDLE_KEY = "pin.idle"
private const val LEAVING_KEY = "pin.leaving"

/** The active profile's idle time before its PIN is asked again. */
fun Library.idleLock(): IdleLock = profileSetting(IDLE_KEY)?.let { stored -> IdleLock.entries.firstOrNull { it.key == stored } } ?: IdleLock.DEFAULT

fun Library.setIdleLock(choice: IdleLock) = setProfileSetting(IDLE_KEY, choice.key.takeIf { choice != IdleLock.DEFAULT })

/** Whether the active profile asks for its PIN whenever Reflux is left (the application is sent away, or the computer locks). Off until chosen. */
fun Library.locksOnLeaving(): Boolean = profileSetting(LEAVING_KEY) == "on"

fun Library.setLocksOnLeaving(on: Boolean) = setProfileSetting(LEAVING_KEY, if (on) "on" else null)

/** The rule for the idle lock, apart from any clock or screen, so that it can be tested as it is. */
object IdleLockRules {
    /**
     * Whether a profile that has a PIN and is open should ask for it now. Never while something plays, in a window or beside the page
     * ([playing]), never when it is already asked ([locked]) or has no PIN, and never before the idle time has passed since the last input.
     */
    fun due(choice: IdleLock, hasPin: Boolean, locked: Boolean, playing: Boolean, lastInputAtMs: Long, nowMs: Long): Boolean {
        val after = choice.milliseconds ?: return false
        if (!hasPin || locked || playing) return false
        return nowMs - lastInputAtMs >= after
    }

    /** How long until the lock could be due, for a timer that sleeps until then; null when it never is. */
    fun nextCheckIn(choice: IdleLock, lastInputAtMs: Long, nowMs: Long): Long? =
        choice.milliseconds?.let { (lastInputAtMs + it - nowMs).coerceAtLeast(0) }
}
