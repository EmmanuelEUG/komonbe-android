package com.emma.proyects.komonbe.core.hardware.qrscanner.domain

import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr

/**
 * Pure domain contract for device camera QR scanner capability and CoDi payload decoding.
 */
interface QrScannerRepository {
    fun hasCameraHardware(): Boolean
    fun hasCameraPermission(): Boolean
    fun decodeFrameLuminance(yuvBytes: ByteArray, width: Int, height: Int): String?
    fun parseCodiPayload(rawText: String): ScannedCodiQr?
}
