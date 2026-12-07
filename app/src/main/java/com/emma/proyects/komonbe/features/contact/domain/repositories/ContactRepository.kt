package com.emma.proyects.komonbe.features.contact.domain.repositories

import com.emma.proyects.komonbe.features.contact.domain.entities.ContactTicket
import com.emma.proyects.komonbe.features.contact.domain.entities.SubmitContactParams

interface ContactRepository {
    suspend fun submitContactMessage(
        params: SubmitContactParams,
        authenticated: Boolean,
    ): Result<ContactTicket>

    suspend fun getMyContactMessages(): Result<List<ContactTicket>>
}
