package dev.reflux.android

import dev.reflux.core.net.LocalNetworkAccess
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * B-290: Android 17 cuts an app off from the home network when its manifest declares the permission and nobody granted it, also
 * below the target that enforces it. Reflux asks only from that target on, so it declares the permission only then.
 */
class LocalNetworkManifestTest {
    @Test
    fun theLocalNetworkPermissionIsDeclaredOnlyWhenRefluxAsksForIt() {
        val target = Regex("""targetSdk = (\d+)""").find(File("build.gradle.kts").readText())!!.groupValues[1].toInt()
        val declared = "android:name=\"${LocalNetworkAccess.PERMISSION}\"" in File("src/main/AndroidManifest.xml").readText()
        val asked = LocalNetworkAccess.state(LocalNetworkAccess.ENFORCED_FROM_SDK, target, granted = false, canAskAgain = true) != LocalNetworkAccess.State.NOT_REQUIRED
        assertEquals(asked, declared, "target $target")
    }
}
