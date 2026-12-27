package com.hadirpro.app.core.security

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import androidx.core.content.ContextCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

interface WifiBssidChecker {
    fun isConnectedToAllowedOfficeWifi(allowedBssids: Set<String>): Boolean
}

@Singleton
class AndroidWifiBssidChecker @Inject constructor(
    @ApplicationContext private val context: Context
) : WifiBssidChecker {

    override fun isConnectedToAllowedOfficeWifi(allowedBssids: Set<String>): Boolean {
        if (allowedBssids.isEmpty()) return false

        val hasLocation = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        if (!hasLocation) return false

        val connectivityManager = context.getSystemService(ConnectivityManager::class.java)
        val network = connectivityManager?.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        if (!capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return false

        val wifiManager = context.applicationContext.getSystemService(WifiManager::class.java)
        @Suppress("DEPRECATION")
        val bssid = wifiManager?.connectionInfo?.bssid ?: return false

        return allowedBssids.any { it.equals(bssid, ignoreCase = true) }
    }
}
