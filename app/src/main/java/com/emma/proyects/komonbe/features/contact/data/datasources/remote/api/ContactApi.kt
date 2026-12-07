package com.emma.proyects.komonbe.features.contact.data.datasources.remote.api

import com.emma.proyects.komonbe.features.contact.data.datasources.remote.models.ContactMessageResponseDto
import com.emma.proyects.komonbe.features.contact.data.datasources.remote.models.CreateContactMessageRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ContactApi {
    @POST("api/v1/contact")
    suspend fun submitPublicContact(
        @Body request: CreateContactMessageRequestDto,
    ): ContactMessageResponseDto

    @POST("api/v1/contact/authenticated")
    suspend fun submitAuthenticatedContact(
        @Body request: CreateContactMessageRequestDto,
    ): ContactMessageResponseDto

    @GET("api/v1/contact/mine")
    suspend fun getMyContactMessages(): List<ContactMessageResponseDto>
}
