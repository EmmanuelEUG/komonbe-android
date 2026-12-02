package com.emma.proyects.komonbe.features.auth.data.datasources.remote.api

import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.AuthResponseDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.LoginRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.emma.proyects.komonbe.features.auth.data.datasources.remote.models.UserProfileResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @GET("api/v1/users/me")
    suspend fun getMyProfile(): UserProfileResponseDto
}
