package dev.reflux.core.net

import dev.reflux.core.net.LocalNetworkAccess.State
import dev.reflux.core.net.LocalNetworkAccess.Step
import dev.reflux.core.source.SourceLocality
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

/** SRC-10: granted, denied and revoked states, and what Reflux does in each (AC-SRC-10-1, AC-SRC-10-2). */
class LocalNetworkAccessTest {
    private val lan = SourceLocality.LOCAL_NETWORK

    @Test
    fun nothingIsAskedWhereItIsNotEnforced() {
        assertEquals(State.NOT_REQUIRED, LocalNetworkAccess.state(deviceSdk = 36, targetSdk = 37, granted = false, canAskAgain = true))
        assertEquals(State.NOT_REQUIRED, LocalNetworkAccess.state(deviceSdk = 37, targetSdk = 36, granted = false, canAskAgain = true), "Reflux's target is 36 today")
        assertEquals(Step.Proceed, LocalNetworkAccess.before(lan, State.NOT_REQUIRED))
    }

    @Test
    fun grantedDeniedAndRevokedAreTold() {
        assertEquals(State.GRANTED, LocalNetworkAccess.state(37, 37, granted = true, canAskAgain = true))
        assertEquals(State.ASKABLE, LocalNetworkAccess.state(37, 37, granted = false, canAskAgain = true))
        assertEquals(State.BLOCKED, LocalNetworkAccess.state(37, 37, granted = false, canAskAgain = false), "refused for good, or revoked in the settings")
        assertEquals(State.GRANTED, LocalNetworkAccess.state(38, 40, granted = true, canAskAgain = false))
    }

    @Test
    fun aServerOnTheHomeNetworkAsksFirstAndExplainsBeforeTheSystemDoes() {
        val first = assertIs<Step.Explain>(LocalNetworkAccess.before(lan, State.ASKABLE))
        assertFalse(first.again)
        assertTrue("home network" in first.why)
        assertTrue(assertIs<Step.Explain>(LocalNetworkAccess.before(lan, State.ASKABLE, refusedBefore = true)).again)
        assertEquals(Step.Proceed, LocalNetworkAccess.before(lan, State.GRANTED))
    }

    @Test
    fun aRefusalIsSaidPlainlyWithTheWayToTheSetting() {
        val step = assertIs<Step.OpenSettings>(LocalNetworkAccess.before(lan, State.BLOCKED))
        assertTrue("turned off" in step.refusal && "settings" in step.refusal)
    }

    @Test
    fun aRefusalThatCannotBeReadIsPossibleOnlyFromAndroid17BelowTheTarget() {
        assertTrue(LocalNetworkAccess.mayBeRefusedUnseen(deviceSdk = 37, targetSdk = 36))
        assertFalse(LocalNetworkAccess.mayBeRefusedUnseen(deviceSdk = 36, targetSdk = 36), "Android 16 never refuses it")
        assertFalse(LocalNetworkAccess.mayBeRefusedUnseen(deviceSdk = 37, targetSdk = 37), "there the permission is declared, asked for and read")
    }

    @Test
    fun anAddressAtHomeIsToldFromOneElsewhere() {
        for (home in listOf("192.168.1.10", "http://192.168.1.10:8096/web", "10.0.0.2:8096", "https://172.16.4.4", "\\\\nas\\Films", "smb://alex@nas/Films", "http://media.local:8096", "server.lan", "[fd00::1]:8096", "fe80::1"))
            assertTrue(LocalNetworkAccess.atHome(home), home)
        for (away in listOf("", "https://media.example.org", "8.8.8.8", "172.32.0.1", "http://localhost:8096", "[2001:db8::1]:8096", "100.100.1.1"))
            assertFalse(LocalNetworkAccess.atHome(away), away)
    }

    @Test
    fun aServerElsewhereNeverAsks() {
        for (state in State.entries) {
            assertEquals(Step.Proceed, LocalNetworkAccess.before(SourceLocality.REMOTE, state))
            assertEquals(Step.Proceed, LocalNetworkAccess.before(SourceLocality.DEVICE, state))
        }
    }

    @Test
    fun anUpgradedInstallationIsAskedOnceAndOnlyIfItHasHomeServers() {
        assertTrue(LocalNetworkAccess.askAfterUpgrade(State.ASKABLE, localSources = 2, askedOnce = false))
        assertFalse(LocalNetworkAccess.askAfterUpgrade(State.ASKABLE, 2, askedOnce = true))
        assertFalse(LocalNetworkAccess.askAfterUpgrade(State.ASKABLE, 0, askedOnce = false))
        assertFalse(LocalNetworkAccess.askAfterUpgrade(State.GRANTED, 2, askedOnce = false))
        assertFalse(LocalNetworkAccess.askAfterUpgrade(State.NOT_REQUIRED, 2, askedOnce = false))
        assertFalse(LocalNetworkAccess.askAfterUpgrade(State.BLOCKED, 2, askedOnce = false), "the system would show nothing; the setting is offered when a connection is needed")
    }
}
