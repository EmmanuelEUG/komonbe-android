package com.emma.proyects.komonbe.features.contact.domain.entities

enum class ContactCategory(val label: String) {
    SOPORTE("Soporte"),
    SUGERENCIA("Sugerencia"),
    REPORTE("Reporte"),
}

data class SupportChannels(
    val email: String = "soporte@komonbe.mx",
    val phone: String = "+529611234567",
    val whatsappNumber: String = "529611234567",
)

data class ContactTicket(
    val id: Int,
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val category: ContactCategory,
    val createdAt: String,
    val supportChannels: SupportChannels = SupportChannels(),
)

data class SubmitContactParams(
    val name: String,
    val email: String,
    val subject: String,
    val message: String,
    val category: ContactCategory,
)
