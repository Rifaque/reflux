package dev.reflux.android

import dev.reflux.core.net.LocalNetworkAccess
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * B-290: Android 17 cuts an app off from the home network when its manifest declares the permission and nobody granted it, and keeps
 * that refusal when a later version no longer declares it. So Reflux declares it, and the activity has to give the experience layer
 * the way to ask; one without the other is the fault itself.
 */
class LocalNetworkManifestTest {
    @Test
    fun thePermissionIsDeclaredAndAskedFor() {
        assertTrue("android:name=\"${LocalNetworkAccess.PERMISSION}\"" in File("src/main/AndroidManifest.xml").readText(), "declared")
        assertTrue("it.homeNetwork = LocalNetworkPermission(" in File("src/main/kotlin/dev/reflux/android/MainActivity.kt").readText(), "asked for")
    }
}
