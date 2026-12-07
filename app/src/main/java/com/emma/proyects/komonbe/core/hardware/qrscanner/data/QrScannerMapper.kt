package com.emma.proyects.komonbe.core.hardware.qrscanner.data

import com.emma.proyects.komonbe.core.hardware.qrscanner.domain.model.ScannedCodiQr
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.net.URI
import java.net.URLDecoder
import java.nio.charset.StandardCharsets

/**
 * Pure parser mapping raw scanned strings (Sandbox URL, Banxico JSON, or KMB reference) into [ScannedCodiQr].
 */
object QrScannerMapper {
    fun parseCodiPayload(rawText: String): ScannedCodiQr? {
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) return null

        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
            val params = uri.rawQuery.orEmpty()
                .split("&")
                .mapNotNull { entry ->
                    val sep = entry.indexOf('=')
                    if (sep <= 0) null else {
                        val key = URLDecoder.decode(entry.substring(0, sep), StandardCharsets.UTF_8)
                        val value = URLDecoder.decode(entry.substring(sep + 1), StandardCharsets.UTF_8)
                        key to value
                    }
                }
                .toMap()
            val ref = params["ref"]?.trim()?.takeIf { it.isNotBlank() } ?: return null
            return ScannedCodiQr(
                rawPayload = trimmed,
                codiReference = ref,
                isSandboxCheckoutUrl = uri.path.orEmpty().contains("/sandbox/codi"),
            )
        }

        if (trimmed.startsWith("{")) {
            val obj = runCatching { Json.parseToJsonElement(trimmed).jsonObject }.getOrNull() ?: return null
            val ref = obj["REF"]?.jsonPrimitive?.content
                ?: obj["ref"]?.jsonPrimitive?.content
                ?: obj["codiReference"]?.jsonPrimitive?.content
                ?: obj["refundReference"]?.jsonPrimitive?.content
                ?: return null
            val amount = obj["AMO"]?.jsonPrimitive?.doubleOrNull
                ?: obj["amount"]?.jsonPrimitive?.doubleOrNull
            return ScannedCodiQr(
                rawPayload = trimmed,
                codiReference = ref.trim(),
                amountMxn = amount,
                isSandboxCheckoutUrl = false,
            )
        }

        if (trimmed.startsWith("KMB-", ignoreCase = true) ||
            trimmed.startsWith("RMB-", ignoreCase = true)
        ) {
            return ScannedCodiQr(
                rawPayload = trimmed,
                codiReference = trimmed,
                isSandboxCheckoutUrl = false,
            )
        }

        return null
    }
}
