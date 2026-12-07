package com.emma.proyects.komonbe.features.contact.data.repositories

import com.emma.proyects.komonbe.core.di.ApiBaseUrl
import com.emma.proyects.komonbe.core.network.ApiErrorParser
import com.emma.proyects.komonbe.core.network.executeApiCall
import com.emma.proyects.komonbe.features.contact.data.datasources.remote.api.ContactApi
import com.emma.proyects.komonbe.features.contact.data.datasources.remote.mapper.toDomain
import com.emma.proyects.komonbe.features.contact.data.datasources.remote.mapper.toRequestDto
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactTicket
import com.emma.proyects.komonbe.features.contact.domain.entities.SubmitContactParams
import com.emma.proyects.komonbe.features.contact.domain.repositories.ContactRepository
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val api: ContactApi,
    private val errorParser: ApiErrorParser,
    @param:ApiBaseUrl private val baseUrl: String,
) : ContactRepository {

    override suspend fun submitContactMessage(
        params: SubmitContactParams,
        authenticated: Boolean,
    ): Result<ContactTicket> = executeApiCall(errorParser, baseUrl) {
        val dto = params.toRequestDto()
        if (authenticated) {
            api.submitAuthenticatedContact(dto).toDomain()
        } else {
            api.submitPublicContact(dto).toDomain()
        }
    }

    override suspend fun getMyContactMessages(): Result<List<ContactTicket>> =
        executeApiCall(errorParser, baseUrl) {
            api.getMyContactMessages().map { it.toDomain() }
        }
}
