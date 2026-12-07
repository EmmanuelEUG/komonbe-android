package com.emma.proyects.komonbe.features.contact.data.datasources.remote.models

import kotlinx.serialization.Serializable

@Serializable
data class CreateContactMessageRequestDto(
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val category: String = "SOPORTE",
)

@Serializable
data class ContactSupportChannelsDto(
    val email: String = "soporte@komonbe.mx",
    val phone: String = "+529601172632",
    val whatsappNumber: String = "529601172632",
)

@Serializable
data class ContactMessageResponseDto(
    val id: Int = 0,
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val category: String = "SOPORTE",
    val createdAt: String = "",
    val supportChannels: ContactSupportChannelsDto = ContactSupportChannelsDto(),
)
