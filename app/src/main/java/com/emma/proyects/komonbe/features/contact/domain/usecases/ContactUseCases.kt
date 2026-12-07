package com.emma.proyects.komonbe.features.contact.domain.usecases

import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactTicket
import com.emma.proyects.komonbe.features.contact.domain.entities.SubmitContactParams
import com.emma.proyects.komonbe.features.contact.domain.repositories.ContactRepository
import javax.inject.Inject

private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

class SubmitContactTicketUseCase @Inject constructor(
    private val contactRepository: ContactRepository,
) {
    suspend operator fun invoke(
        params: SubmitContactParams,
        authenticated: Boolean,
    ): Result<ContactTicket> {
        val cleanName = params.name.trim()
        val cleanEmail = params.email.trim().lowercase()
        val cleanSubject = params.subject.trim()
        val cleanMessage = params.message.trim()

        val fieldErrors = linkedMapOf<String, String>()
        if (cleanName.length < 3) {
            fieldErrors["name"] = "Ingresa tu nombre completo (mínimo 3 caracteres)"
        }
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            fieldErrors["email"] = "Ingresa un correo electrónico válido"
        }
        if (cleanSubject.length < 4) {
            fieldErrors["subject"] = "El asunto debe tener al menos 4 caracteres"
        }
        if (cleanMessage.length < 10) {
            fieldErrors["message"] = "Describe tu consulta o reporte (mínimo 10 caracteres)"
        }

        if (fieldErrors.isNotEmpty()) {
            return Result.failure(
                ApiException(
                    code = "CLIENT_VALIDATION_ERROR",
                    message = "Revisa los campos marcados antes de enviar",
                    fieldErrors = fieldErrors,
                ),
            )
        }

        return contactRepository.submitContactMessage(
            params.copy(
                name = cleanName,
                email = cleanEmail,
                subject = cleanSubject,
                message = cleanMessage,
            ),
            authenticated = authenticated,
        )
    }
}

class GetMyContactTicketsUseCase @Inject constructor(
    private val contactRepository: ContactRepository,
) {
    suspend operator fun invoke(): Result<List<ContactTicket>> = contactRepository.getMyContactMessages()
}
