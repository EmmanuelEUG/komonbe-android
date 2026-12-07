package com.emma.proyects.komonbe.features.contact.data.datasources.remote.mapper

import com.emma.proyects.komonbe.features.contact.data.datasources.remote.models.ContactMessageResponseDto
import com.emma.proyects.komonbe.features.contact.data.datasources.remote.models.CreateContactMessageRequestDto
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactCategory
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactTicket
import com.emma.proyects.komonbe.features.contact.domain.entities.SubmitContactParams
import com.emma.proyects.komonbe.features.contact.domain.entities.SupportChannels

fun SubmitContactParams.toRequestDto(): CreateContactMessageRequestDto = CreateContactMessageRequestDto(
    name = name,
    email = email,
    subject = subject,
    message = message,
    category = category.name,
)

fun ContactMessageResponseDto.toDomain(): ContactTicket = ContactTicket(
    id = id,
    name = name,
    email = email,
    subject = subject,
    message = message,
    category = ContactCategory.entries.firstOrNull {
        it.name.equals(category.trim(), ignoreCase = true)
    } ?: ContactCategory.SOPORTE,
    createdAt = createdAt,
    supportChannels = SupportChannels(
        email = supportChannels.email,
        phone = supportChannels.phone,
        whatsappNumber = supportChannels.whatsappNumber,
    ),
)
