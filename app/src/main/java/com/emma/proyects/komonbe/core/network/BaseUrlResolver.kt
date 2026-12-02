package com.emma.proyects.komonbe.core.network

import android.os.Build

/**
 * Resolves the local backend URL automatically for emulators (10.0.2.2) and USB physical devices (127.0.0.1 via adb reverse).
 */
object BaseUrlResolver {

    fun resolve(configuredUrl: String, isEmulator: Boolean = isRunningOnEmulator()): String {
        val trimmed = configuredUrl.trim()
        if (trimmed.isNotEmpty() && !trimmed.equals("auto", ignoreCase = true)) {
            return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        }
        return if (isEmulator) {
            "http://10.0.2.2:8080/"
        } else {
            "http://127.0.0.1:8080/"
        }
    }

    private fun isRunningOnEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT.lowercase()
        val model = Build.MODEL.lowercase()
        val hardware = Build.HARDWARE.lowercase()
        val product = Build.PRODUCT.lowercase()
        return fingerprint.startsWith("generic") ||
            fingerprint.startsWith("unknown") ||
            fingerprint.contains("emulator") ||
            model.contains("google_sdk") ||
            model.contains("emulator") ||
            model.contains("android sdk built for") ||
            hardware.contains("goldfish") ||
            hardware.contains("ranchu") ||
            product.contains("sdk") ||
            product.contains("emulator")
    }
}
