package dev.reflux.android.download

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.PowerManager
import dev.reflux.core.offline.DeviceConditions

/**
 * What this device says about the moment, for the rules of the download queue (DOWN-10): a network that is metered, a battery that is
 * low. What the platform cannot say (a television has no battery, no network at all) asks for nothing.
 */
class AndroidConditions(private val context: Context) {
    private val connectivity = context.getSystemService(ConnectivityManager::class.java)
    private val power = context.getSystemService(PowerManager::class.java)

    fun current(): DeviceConditions {
        val unmetered = runCatching {
            val network = connectivity?.activeNetwork ?: return@runCatching null
            connectivity.getNetworkCapabilities(network)?.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
        }.getOrNull()
        val battery = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val present = battery?.getBooleanExtra(BatteryManager.EXTRA_PRESENT, true) ?: false
        val level = battery?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = battery?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        val percent = if (present && level >= 0 && scale > 0) level * 100 / scale else null
        val charging = (battery?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0) != 0
        return DeviceConditions.from(unmetered, percent, charging, systemSaysLow = present && power?.isPowerSaveMode == true)
    }

    /**
     * Calls [onNetworkBack] when a network (re)appears, and [onChange] whenever the conditions are not what they were. Returns what undoes it.
     */
    fun watch(onNetworkBack: () -> Unit, onChange: () -> Unit): () -> Unit {
        var last = current()
        fun check() {
            val now = current()
            if (now != last) {
                last = now
                onChange()
            }
        }
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { onNetworkBack(); check() }
            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) = check()
            override fun onLost(network: Network) = check()
        }
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) = check()
        }
        runCatching { connectivity?.registerDefaultNetworkCallback(callback) }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_BATTERY_CHANGED)
            addAction(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        }
        if (Build.VERSION.SDK_INT >= 33) context.registerReceiver(receiver, filter, Context.RECEIVER_NOT_EXPORTED) else context.registerReceiver(receiver, filter)
        return {
            runCatching { connectivity?.unregisterNetworkCallback(callback) }
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
}
