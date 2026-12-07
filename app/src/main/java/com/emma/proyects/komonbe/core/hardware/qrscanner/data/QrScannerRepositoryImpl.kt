package com.emma.proyects.komonbe.core.hardware.qrscanner.data

import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.QrScannerRepository
import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr
import javax.inject.Inject

class QrScannerRepositoryImpl @Inject constructor(
    private val dataSource: QrScannerDataSource,
) : QrScannerRepository {
    override fun hasCameraHardware(): Boolean = dataSource.hasCameraHardware()

    override fun hasCameraPermission(): Boolean = dataSource.hasCameraPermission()

    override fun decodeFrameLuminance(yuvBytes: ByteArray, width: Int, height: Int): String? =
        dataSource.decodeYuvFrame(yuvBytes, width, height)

    override fun parseCodiPayload(rawText: String): ScannedCodiQr? =
        QrScannerMapper.parseCodiPayload(rawText)
}
