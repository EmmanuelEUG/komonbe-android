package com.emma.proyects.komonbe.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import com.emma.proyects.komonbe.core.hardware.haptics.domain.usecases.TriggerHapticFeedbackUseCase
import com.emma.proyects.komonbe.core.network.ApiException
import com.emma.proyects.komonbe.features.auth.domain.usecases.ObserveSessionUseCase
import com.emma.proyects.komonbe.features.contact.domain.entities.ContactCategory
import com.emma.proyects.komonbe.features.contact.domain.entities.SubmitContactParams
import com.emma.proyects.komonbe.features.contact.domain.usecases.GetMyContactTicketsUseCase
import com.emma.proyects.komonbe.features.contact.domain.usecases.SubmitContactTicketUseCase
import com.emma.proyects.komonbe.features.contact.presentation.screens.ContactUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val submitContactTicketUseCase: SubmitContactTicketUseCase,
    private val getMyContactTicketsUseCase: GetMyContactTicketsUseCase,
    private val observeSessionUseCase: ObserveSessionUseCase,
    private val triggerHapticFeedbackUseCase: TriggerHapticFeedbackUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUIState())
    val uiState = _uiState.asStateFlow()

    init {
        prefillFromSession()
    }

    private fun prefillFromSession() {
        viewModelScope.launch {
            val session = observeSessionUseCase().firstOrNull()
            if (session != null) {
                _uiState.update {
                    it.copy(
                        name = it.name.ifBlank { session.user.fullName },
                        email = it.email.ifBlank { session.user.email },
                        isAuthenticated = true,
                    )
                }
                loadMyTickets()
            }
        }
    }

    fun loadMyTickets() {
        if (!_uiState.value.isAuthenticated || _uiState.value.isLoadingHistory) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingHistory = true) }
            getMyContactTicketsUseCase().onSuccess { list ->
                _uiState.update { it.copy(isLoadingHistory = false, myTickets = list) }
            }.onFailure {
                _uiState.update { it.copy(isLoadingHistory = false) }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, fieldErrors = it.fieldErrors - "name", error = null) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, fieldErrors = it.fieldErrors - "email", error = null) }
    }

    fun onSubjectChange(value: String) {
        _uiState.update { it.copy(subject = value, fieldErrors = it.fieldErrors - "subject", error = null) }
    }

    fun onMessageChange(value: String) {
        _uiState.update { it.copy(message = value, fieldErrors = it.fieldErrors - "message", error = null) }
    }

    fun onCategorySelected(category: ContactCategory) {
        _uiState.update { it.copy(selectedCategory = category, error = null) }
    }

    fun dismissMessages() {
        _uiState.update { it.copy(error = null, successMessage = null) }
    }

    fun onSubmitClick() {
        val current = _uiState.value
        if (current.isSubmitting) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isSubmitting = true,
                    fieldErrors = emptyMap(),
                    error = null,
                    successMessage = null,
                )
            }

            val result = submitContactTicketUseCase(
                params = SubmitContactParams(
                    name = current.name,
                    email = current.email,
                    subject = current.subject,
                    message = current.message,
                    category = current.selectedCategory,
                ),
                authenticated = current.isAuthenticated,
            )

            _uiState.update { state ->
                result.fold(
                    onSuccess = { created ->
                        viewModelScope.launch {
                            triggerHapticFeedbackUseCase(HapticFeedbackType.BOOKING_RESERVED)
                        }
                        state.copy(
                            isSubmitting = false,
                            subject = "",
                            message = "",
                            fieldErrors = emptyMap(),
                            error = null,
                            successMessage = "Mensaje #${created.id} enviado a soporte KomonBe. Te responderemos a ${created.email}.",
                            supportChannels = created.supportChannels.takeUnless { channels ->
                                channels.phone.contains("9611234567") ||
                                    channels.whatsappNumber.contains("9611234567")
                            } ?: state.supportChannels,
                            myTickets = listOf(created) + state.myTickets,
                        )
                    },
                    onFailure = { throwable ->
                        viewModelScope.launch {
                            triggerHapticFeedbackUseCase(HapticFeedbackType.ACTION_ERROR)
                        }
                        val apiError = throwable as? ApiException
                        val fields = apiError?.fieldErrors.orEmpty()
                        state.copy(
                            isSubmitting = false,
                            fieldErrors = fields,
                            error = if (apiError?.code == "CLIENT_VALIDATION_ERROR" && fields.isNotEmpty()) {
                                null
                            } else {
                                throwable.message ?: "No se pudo enviar tu mensaje"
                            },
                        )
                    },
                )
            }
        }
    }
}
