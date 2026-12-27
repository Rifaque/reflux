package dev.reflux.core.net

import dev.reflux.core.net.LocalNetworkAccess.State
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** SRC-10: granted, denied and revoked states (AC-SRC-10-1); what is shown and asked in each is `HomeNetworkUiTest`. */
class LocalNetworkAccessTest {
    @Test
    fun nothingIsAskedWhereItIsNotEnforced() {
        assertEquals(State.NOT_REQUIRED, LocalNetworkAccess.state(deviceSdk = 36, granted = false, canAskAgain = true))
        assertFalse(State.NOT_REQUIRED.closed || State.GRANTED.closed)
        assertTrue(State.ASKABLE.closed && State.BLOCKED.closed)
    }

    @Test
    fun grantedDeniedAndRevokedAreTold() {
        assertEquals(State.GRANTED, LocalNetworkAccess.state(37, granted = true, canAskAgain = true))
        assertEquals(State.ASKABLE, LocalNetworkAccess.state(37, granted = false, canAskAgain = true))
        assertEquals(State.BLOCKED, LocalNetworkAccess.state(37, granted = false, canAskAgain = false), "refused for good, or revoked in the settings")
        assertEquals(State.GRANTED, LocalNetworkAccess.state(38, granted = true, canAskAgain = false))
    }

    @Test
    fun anAddressAtHomeIsToldFromOneElsewhere() {
        for (home in listOf("192.168.1.10", "http://192.168.1.10:8096/web", "10.0.0.2:8096", "https://172.16.4.4", "\\\\nas\\Films", "smb://alex@nas/Films", "http://media.local:8096", "server.lan", "[fd00::1]:8096", "fe80::1"))
            assertTrue(LocalNetworkAccess.atHome(home), home)
        for (away in listOf("", "https://media.example.org", "8.8.8.8", "172.32.0.1", "http://localhost:8096", "[2001:db8::1]:8096", "100.100.1.1"))
            assertFalse(LocalNetworkAccess.atHome(away), away)
    }
}
