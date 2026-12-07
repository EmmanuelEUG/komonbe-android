package com.emma.proyects.komonbe.core.hardware.qrscanner.domain.usecases

import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.QrScannerRepository
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr
import javax.inject.Inject

class ScanCodiQrUseCase @Inject constructor(
    private val qrScannerRepository: QrScannerRepository,
) {
    fun isCameraAvailable(): Boolean = qrScannerRepository.hasCameraHardware()
    fun hasCameraPermission(): Boolean = qrScannerRepository.hasCameraPermission()
    fun decodeCameraFrame(yuvBytes: ByteArray, width: Int, height: Int): ScannedCodiQr? {
        val raw = qrScannerRepository.decodeFrameLuminance(yuvBytes, width, height) ?: return null
        return qrScannerRepository.parseCodiPayload(raw)
    }
    fun parseRawPayload(rawText: String): ScannedCodiQr? =
        qrScannerRepository.parseCodiPayload(rawText)
}
