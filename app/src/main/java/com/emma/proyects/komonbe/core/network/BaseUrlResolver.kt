package com.emma.proyects.komonbe.core.network

import android.os.Build

/**
 * Resolves the local backend URL automatically for emulators (10.0.2.2) and USB physical devices (127.0.0.1 via adb reverse).
 */
object BaseUrlResolver {

    fun resolve(configuredUrl: String, isEmulator: Boolean? = null): String {
        val trimmed = configuredUrl.trim()
        if (trimmed.isNotEmpty() && !trimmed.equals("auto", ignoreCase = true)) {
            return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
        }
        val runningOnEmulator = isEmulator ?: isRunningOnEmulator()
        return if (runningOnEmulator) {
            "http://10.0.2.2:8080/"
        } else {
            "http://127.0.0.1:8080/"
        }
    }

    private fun isRunningOnEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT?.lowercase().orEmpty()
        val model = Build.MODEL?.lowercase().orEmpty()
        val hardware = Build.HARDWARE?.lowercase().orEmpty()
        val product = Build.PRODUCT?.lowercase().orEmpty()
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
