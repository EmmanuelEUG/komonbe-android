package com.emma.proyects.komonbe.features.notifications.domain.usecases

import com.emma.proyects.komonbe.features.notifications.domain.entities.PushAlert
import com.emma.proyects.komonbe.features.notifications.domain.repositories.PushRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObservePushAlertsUseCase @Inject constructor(
    private val pushRepository: PushRepository,
) {
    operator fun invoke(): Flow<PushAlert> = pushRepository.observeInAppAlerts()
}
