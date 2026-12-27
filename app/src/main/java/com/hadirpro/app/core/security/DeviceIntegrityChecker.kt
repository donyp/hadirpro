package com.hadirpro.app.core.security

import android.os.Build
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

data class DeviceIntegrityStatus(
    val isRooted: Boolean,
    val isEmulator: Boolean
) {
    val isTrusted: Boolean get() = !isRooted && !isEmulator
}

interface DeviceIntegrityChecker {
    fun check(): DeviceIntegrityStatus
}

@Singleton
class AndroidDeviceIntegrityChecker @Inject constructor() : DeviceIntegrityChecker {

    override fun check(): DeviceIntegrityStatus {
        return DeviceIntegrityStatus(
            isRooted = hasSuBinary() || hasTestKeys(),
            isEmulator = isRunningOnEmulator()
        )
    }

    private fun hasSuBinary(): Boolean {
        val paths = listOf(
            "/system/bin/su",
            "/system/xbin/su",
            "/sbin/su",
            "/system/sd/xbin/su",
            "/data/local/su"
        )
        return paths.any { File(it).exists() }
    }

    private fun hasTestKeys(): Boolean {
        return Build.TAGS?.contains("test-keys") == true
    }

    private fun isRunningOnEmulator(): Boolean {
        return Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.MODEL.contains("google_sdk") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for x86") ||
            Build.MANUFACTURER.contains("Genymotion")
    }
}
