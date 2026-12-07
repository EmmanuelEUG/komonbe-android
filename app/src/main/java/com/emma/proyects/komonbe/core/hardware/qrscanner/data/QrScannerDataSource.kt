package com.emma.proyects.komonbe.core.hardware.qrscanner.data

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.common.HybridBinarizer
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Hardware camera metadata + real-time YUV QR frame decoder backed by ZXing MultiFormatReader.
 */
@Singleton
class QrScannerDataSource @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val packageManager: PackageManager,
) {
    private val qrReader = MultiFormatReader().apply {
        setHints(
            mapOf(
                DecodeHintType.POSSIBLE_FORMATS to listOf(BarcodeFormat.QR_CODE),
                DecodeHintType.TRY_HARDER to true,
            ),
        )
    }

    fun hasCameraHardware(): Boolean =
        packageManager.hasSystemFeature(PackageManager.FEATURE_CAMERA_ANY)

    fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED

    fun decodeYuvFrame(yuvBytes: ByteArray, width: Int, height: Int): String? {
        if (width <= 0 || height <= 0 || yuvBytes.size < width * height) return null
        return runCatching {
            val source = PlanarYUVLuminanceSource(
                yuvBytes,
                width,
                height,
                0,
                0,
                width,
                height,
                false,
            )
            val bitmap = BinaryBitmap(HybridBinarizer(source))
            qrReader.decodeWithState(bitmap).text
        }.getOrNull().also {
            qrReader.reset()
        }
    }
}
