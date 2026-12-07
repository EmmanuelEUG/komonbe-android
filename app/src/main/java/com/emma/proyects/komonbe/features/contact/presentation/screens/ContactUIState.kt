package com.emma.proyects.komonbe.features.contact.presentation.screens

import com.emma.proyects.komonbe.features.contact.domain.entities.ContactCategory
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactTicket
import com.emma.proyects.komonbe.features.contact.domain.entities.SupportChannels

data class ContactUIState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val selectedCategory: ContactCategory = ContactCategory.SOPORTE,
    val isAuthenticated: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingHistory: Boolean = false,
    val fieldErrors: Map<String, String> = emptyMap(),
    val error: String? = null,
    val successMessage: String? = null,
    val myTickets: List<ContactTicket> = emptyList(),
    val supportChannels: SupportChannels = SupportChannels(),
)
