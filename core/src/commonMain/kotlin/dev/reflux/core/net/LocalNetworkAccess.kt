package dev.reflux.core.net

import dev.reflux.core.source.SourceLocality

/**
 * Android 17 blocks every connection to a home server of an app that targets it until `ACCESS_LOCAL_NETWORK` is granted
 * (SRC-10). This is the decision of when to ask and what to say, apart from the platform, so that every state is tested:
 * Reflux asks when a server on the local network is added or first needed, says why before the system's own question, says
 * plainly when it was refused with the way to the system's setting, and never asks twice in a row for nothing.
 *
 * Below the target that enforces it nothing is asked ([State.NOT_REQUIRED]), and the manifest must not declare the permission:
 * Android 17 blocks an app that declares it and was not granted it, whatever its target (B-290). It is declared again, with
 * this flow, the day the target is raised (D-36).
 */
object LocalNetworkAccess {
    /** The permission; in the manifest only from the target that enforces it (B-290). */
    const val PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

    /** The first Android version (API level) that enforces it, for an app that targets it. */
    const val ENFORCED_FROM_SDK = 37

    /** Where a permission stands. */
    enum class State {
        /** The device's Android or Reflux's target does not enforce it. */
        NOT_REQUIRED,
        GRANTED,

        /** Never asked, or the system will ask again. */
        ASKABLE,

        /** Refused, and the system will not show its question again: only the system's setting can grant it (or it was revoked there). */
        BLOCKED,
    }

    /** What to do before a connection to a source. */
    sealed interface Step {
        /** Connect. */
        data object Proceed : Step

        /** Say [why] in text first, then the system's question; [again] is true when it was refused before. */
        data class Explain(val why: String, val again: Boolean) : Step

        /** Say [refusal] and offer the system's setting for Reflux; connecting would fail. */
        data class OpenSettings(val refusal: String) : Step
    }

    /** What the platform says. [canAskAgain] is whether the system would still show its question (false once it will not). */
    fun state(deviceSdk: Int, targetSdk: Int, granted: Boolean, canAskAgain: Boolean): State = when {
        deviceSdk < ENFORCED_FROM_SDK || targetSdk < ENFORCED_FROM_SDK -> State.NOT_REQUIRED
        granted -> State.GRANTED
        canAskAgain -> State.ASKABLE
        else -> State.BLOCKED
    }

    /** Whether a source at [locality] is reached through the local network at all: a remote server or a folder on the device is not. */
    fun concerns(locality: SourceLocality): Boolean = locality == SourceLocality.LOCAL_NETWORK

    /** What to do before connecting to a source at [locality], the permission standing at [state] and [refusedBefore] telling whether it was refused already. */
    fun before(locality: SourceLocality, state: State, refusedBefore: Boolean = false): Step = when {
        !concerns(locality) -> Step.Proceed
        state == State.NOT_REQUIRED || state == State.GRANTED -> Step.Proceed
        state == State.ASKABLE -> Step.Explain(EXPLANATION, again = refusedBefore)
        else -> Step.OpenSettings(REFUSAL)
    }

    /**
     * An installation that had servers before the permission existed is asked once after the upgrade, never again by this
     * rule (AC-SRC-10-2): [state] asks, [localSources] is how many of its sources are on the local network, [askedOnce] whether
     * that question was put already. Connections are never held back by it.
     */
    fun askAfterUpgrade(state: State, localSources: Int, askedOnce: Boolean): Boolean = state == State.ASKABLE && localSources > 0 && !askedOnce

    /**
     * Whether Android may hold a refusal of its own that Reflux cannot read: from Android 17 on, below the target that
     * enforces the permission. The builds 90035 and 90036 declared it, and Android keeps what it recorded for them (B-290).
     * An undeclared permission always reads as refused, so this says only that it is possible.
     */
    fun mayBeRefusedUnseen(deviceSdk: Int, targetSdk: Int): Boolean = deviceSdk >= ENFORCED_FROM_SDK && targetSdk < ENFORCED_FROM_SDK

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

    /** Said where a home address did not answer and [mayBeRefusedUnseen]. */
    const val MAYBE_REFUSED = "Android may be keeping Reflux from your home network. In Android's settings for Reflux, open Permissions, " +
        "then Nearby devices, and choose Allow. Then connect again."

    /** Said before the system's question. */
    const val EXPLANATION = "Android needs your permission before Reflux can reach servers on your home network, such as a Jellyfin, Plex or file server. " +
        "Reflux uses it only to connect to the servers you add."

    /** Said when it was refused and the system will not ask again. */
    const val REFUSAL = "Reflux can't reach servers on your home network because access to the local network is turned off. " +
        "You can turn it on in Android's settings for Reflux, under Permissions."
}
