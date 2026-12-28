package com.example.util

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.BatteryManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext

data class DeviceHealthStatus(
    val batteryPercent: Int = 100,
    val isCharging: Boolean = false,
    val isNetworkAvailable: Boolean = true,
    val isLowBandwidthOrOffline: Boolean = false
) {
    val shouldSuggestEmergencyLite: Boolean
        get() = (!isCharging && batteryPercent in 1..15) || !isNetworkAvailable || isLowBandwidthOrOffline
}

@Composable
fun rememberDeviceHealthStatus(): DeviceHealthStatus {
    val context = LocalContext.current
    var status by remember { mutableStateOf(readSnapshot(context)) }

    DisposableEffect(context) {
        val batteryReceiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                status = readSnapshot(context)
            }
        }
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)

        val cm = context.getSystemService(ConnectivityManager::class.java)
        val networkCallback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                status = readSnapshot(context)
            }

            override fun onLost(network: Network) {
                status = readSnapshot(context)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                status = readSnapshot(context)
            }
        }
        runCatching { cm?.registerDefaultNetworkCallback(networkCallback) }

        onDispose {
            runCatching { context.unregisterReceiver(batteryReceiver) }
            runCatching { cm?.unregisterNetworkCallback(networkCallback) }
        }
    }

    return status
}

private fun readSnapshot(context: Context): DeviceHealthStatus {
    val bm = context.getSystemService(BatteryManager::class.java)
    val level = bm?.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)?.takeIf { it in 0..100 } ?: 100
    val isCharging = bm?.isCharging ?: false

    val cm = context.getSystemService(ConnectivityManager::class.java)
    val network = cm?.activeNetwork
    val caps = cm?.getNetworkCapabilities(network)
    val hasNet = caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    val downKbps = caps?.linkDownstreamBandwidthKbps ?: 10_000
    val lowBandwidth = !hasNet || downKbps < 250

    return DeviceHealthStatus(
        batteryPercent = level,
        isCharging = isCharging,
        isNetworkAvailable = hasNet,
        isLowBandwidthOrOffline = lowBandwidth
    )
}
