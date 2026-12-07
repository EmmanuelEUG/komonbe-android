package com.emma.proyects.komonbe.core.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: TokenProvider,
    private val sessionExpiryHandler: SessionExpiryHandler? = null,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val token = tokenProvider.currentToken()
        val hasExistingAuth = original.header("Authorization") != null
        val sendAuthHeader = !token.isNullOrBlank() && !hasExistingAuth
        val authenticated = if (sendAuthHeader) {
            original.newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        } else {
            original
        }
        val response = chain.proceed(authenticated)
        if (response.code == 401 && (sendAuthHeader || hasExistingAuth)) {
            sessionExpiryHandler?.notifySessionExpired()
        }
        return response
    }
}
