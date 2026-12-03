package com.emma.proyects.komonbe.core.realtime

import com.emma.proyects.komonbe.core.network.BaseUrlResolver

/**
 * POR IMPLEMENTAR (DESHABILITADO EN RUNTIME):
 * Resolves the REST BASE_URL into the authenticated KomonBe WebSocket endpoint URL.
 */
object WebSocketUrlResolver {
    fun resolve(rawBaseUrl: String, path: String = "ws/komonbe"): String {
        val normalizedHttp = BaseUrlResolver.resolve(rawBaseUrl)
        val cleanPath = path.trimStart('/')
        val wsBase = when {
            normalizedHttp.startsWith("https://", ignoreCase = true) ->
                "wss://" + normalizedHttp.substring(8)
            normalizedHttp.startsWith("http://", ignoreCase = true) ->
                "ws://" + normalizedHttp.substring(7)
            else -> normalizedHttp
        }
        return "$wsBase$cleanPath"
    }
}
