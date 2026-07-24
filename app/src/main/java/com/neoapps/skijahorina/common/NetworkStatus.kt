package com.neoapps.skijahorina.common

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object NetworkStatus {

    fun isOnline(context: Context): Boolean {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return false
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            // VALIDATED is flaky on some OEM/Wi‑Fi combos (incl. Xiaomi); INTERNET is enough.
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (_: SecurityException) {
            // Some OEMs throw without ACCESS_NETWORK_STATE; assume online so features still open.
            true
        } catch (_: Exception) {
            true
        }
    }
}
