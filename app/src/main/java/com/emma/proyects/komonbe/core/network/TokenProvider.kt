package com.emma.proyects.komonbe.core.network

fun interface TokenProvider {
    fun currentToken(): String?
}
