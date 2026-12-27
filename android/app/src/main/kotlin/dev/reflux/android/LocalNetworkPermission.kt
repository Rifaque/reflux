package dev.reflux.android

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.reflux.core.net.LocalNetworkAccess
import dev.reflux.ui.state.HomeNetworkPermission

/**
 * Where Android's local network permission stands for Reflux (SRC-10), read from the system and from the one thing the system
 * does not tell: whether Reflux has asked before (a permission refused and not to be asked again looks, to the system, like one
 * never asked). The decision itself, and the words, are [LocalNetworkAccess]'s.
 *
 * [mayExplain] is the activity's `shouldShowRequestPermissionRationale`, [question] puts the system's question and ends when it
 * is answered, and [open] starts the system's page. The activity calls [read] whenever it comes to the front, since the
 * permission can be changed in the settings meanwhile.
 */
internal class LocalNetworkPermission(
    private val context: Context,
    private val mayExplain: (String) -> Boolean,
    private val question: suspend (String) -> Unit,
    private val open: (Intent) -> Unit,
    private val deviceSdk: Int = Build.VERSION.SDK_INT,
) : HomeNetworkPermission {
    private val memory = context.getSharedPreferences("local_network_permission", Context.MODE_PRIVATE)

    override var state: LocalNetworkAccess.State by mutableStateOf(now())
        private set

    private var away by mutableStateOf(memory.getBoolean(PUT_AWAY, false))
    override var putAway: Boolean
        get() = away
        set(value) {
            away = value
            memory.edit().putBoolean(PUT_AWAY, value).apply()
        }

    /** Reads the state again. */
    fun read() {
        state = now()
    }

    private fun now(): LocalNetworkAccess.State {
        val granted = context.checkSelfPermission(LocalNetworkAccess.PERMISSION) == PackageManager.PERMISSION_GRANTED
        // Not asked yet, or refused with the system still willing to ask again (rationale); otherwise nothing more is shown.
        val canAskAgain = !memory.getBoolean(ASKED, false) || mayExplain(LocalNetworkAccess.PERMISSION)
        return LocalNetworkAccess.state(deviceSdk, granted, canAskAgain)
    }

    override suspend fun ask(): LocalNetworkAccess.State {
        read()
        if (state != LocalNetworkAccess.State.ASKABLE) return state
        question(LocalNetworkAccess.PERMISSION)
        // Only an answer counts as asked: a question that a turned screen took away is put again.
        memory.edit().putBoolean(ASKED, true).apply()
        read()
        return state
    }

    /** Reflux's own page in the system's settings, where the permission is turned on after a refusal. */
    override fun openSettings(): Boolean =
        runCatching { open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))) }.isSuccess

    private companion object {
        const val ASKED = "asked"
        const val PUT_AWAY = "put_away"
    }
}
