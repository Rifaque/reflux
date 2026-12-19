package dev.reflux.android

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import dev.reflux.core.net.LocalNetworkAccess

/**
 * Where Android's local network permission stands for Reflux (SRC-10), read from the system and from the one thing the system
 * does not tell: whether Reflux has asked before (a permission refused and not to be asked again looks, to the system, like one
 * never asked). The decision itself, and the words, are [LocalNetworkAccess]'s.
 */
internal class LocalNetworkPermission(private val context: Context) {
    private val memory = context.getSharedPreferences("local_network_permission", Context.MODE_PRIVATE)

    /** Whether the system's question has been put before. */
    val asked: Boolean get() = memory.getBoolean(ASKED, false)

    /** Whether the one question after an upgrade was put (AC-SRC-10-2). */
    var askedAfterUpgrade: Boolean
        get() = memory.getBoolean(UPGRADE, false)
        set(value) = memory.edit().putBoolean(UPGRADE, value).apply()

    fun state(activity: Activity? = null): LocalNetworkAccess.State {
        val granted = context.checkSelfPermission(LocalNetworkAccess.PERMISSION) == PackageManager.PERMISSION_GRANTED
        // Not asked yet, or refused with the system still willing to ask again (rationale); otherwise nothing more is shown.
        val canAskAgain = !asked || activity?.shouldShowRequestPermissionRationale(LocalNetworkAccess.PERMISSION) == true
        return LocalNetworkAccess.state(Build.VERSION.SDK_INT, context.applicationInfo.targetSdkVersion, granted, canAskAgain)
    }

    /** The system's question is about to be put: from now on it is known to have been asked. */
    fun noteAsked() = memory.edit().putBoolean(ASKED, true).apply()

    /** Reflux's own page in the system's settings, where the permission is turned on after a refusal. */
    fun settingsIntent(): Intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))

    private companion object {
        const val ASKED = "asked"
        const val UPGRADE = "asked_after_upgrade"
    }
}
