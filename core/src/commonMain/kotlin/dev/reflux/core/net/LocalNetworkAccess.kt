package dev.reflux.core.net

/**
 * Android 17 blocks every connection to a home server of an app that targets it until `ACCESS_LOCAL_NETWORK` is granted
 * (SRC-10). This is the decision of when to ask and what to say, apart from the platform, so that every state is tested:
 * Reflux asks when a server on the local network is added or first needed, says why before the system's own question, says
 * plainly when it was refused with the way to the system's setting, and never asks twice in a row for nothing.
 *
 * Android 17 enforces it for every app that declares it, whatever the app's target. Reflux declares it below that target too:
 * a phone that once had a build with the declaration keeps the refusal recorded then, an update without the declaration does not
 * lift it, and only an app that declares the permission can ask for it (B-290).
 */
object LocalNetworkAccess {
    /** The permission, declared in the manifest at every target (B-290). */
    const val PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

    /** The first Android version (API level) that enforces it, for an app that declares it. */
    const val ENFORCED_FROM_SDK = 37

    /** Where a permission stands. */
    enum class State {
        /** The device's Android does not know it. */
        NOT_REQUIRED,
        GRANTED,

        /** Never asked, or the system will ask again. */
        ASKABLE,

        /** Refused, and the system will not show its question again: only the system's setting can grant it (or it was revoked there). */
        BLOCKED,
        ;

        /** Whether the home network is closed to Reflux now. */
        val closed: Boolean get() = this == ASKABLE || this == BLOCKED
    }

    /** What the platform says. [canAskAgain] is whether the system would still show its question (false once it will not). */
    fun state(deviceSdk: Int, granted: Boolean, canAskAgain: Boolean): State = when {
        deviceSdk < ENFORCED_FROM_SDK -> State.NOT_REQUIRED
        granted -> State.GRANTED
        canAskAgain -> State.ASKABLE
        else -> State.BLOCKED
    }

    /** Whether what was typed as a server's or a share's address is one on the home network. */
    fun atHome(address: String): Boolean {
        val host = address.trim().replace('\\', '/').substringAfter("://").trimStart('/').substringBefore('/').substringAfterLast('@').lowercase()
            .let { if (it.startsWith("[")) it.drop(1).substringBefore(']') else if (it.count { c -> c == ':' } == 1) it.substringBefore(':') else it }
        if (host.isEmpty()) return false
        val octets = host.split('.').map { it.toIntOrNull() }
        if (octets.size == 4 && octets.all { it != null }) {
            val (a, b) = octets.map { it!! }
            return a == 10 || (a == 192 && b == 168) || (a == 172 && b in 16..31) || (a == 169 && b == 254)
        }
        if (':' in host) return host.startsWith("fd") || host.startsWith("fc") || host.startsWith("fe80")
        return host != "localhost" && ('.' !in host || HOME_NAMES.any(host::endsWith))
    }

    private val HOME_NAMES = listOf(".local", ".lan", ".home", ".internal", ".home.arpa")

    /** Said before the system's question. */
    const val EXPLANATION = "Android needs your permission before Reflux can reach servers on your home network, such as a Jellyfin, Plex or file server. " +
        "Android calls them nearby devices. Reflux uses it only to connect to the servers you add."

    /** Said when it was refused and the system will not ask again. */
    const val REFUSAL = "Reflux can't reach servers on your home network because access to the local network is turned off. " +
        "In Android's settings for Reflux, open Permissions, then Nearby devices, and choose Allow."
}
