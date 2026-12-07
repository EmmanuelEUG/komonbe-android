package com.emma.proyects.komonbe.core.hardware.haptics.data

import com.emma.proyects.komonbe.core.hardware.haptics.domain.HapticRepository
import com.emma.proyects.komonbe.core.hardware.haptics.domain.model.HapticFeedbackType
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

class HapticRepositoryImpl @Inject constructor(
    private val dataSource: HapticDataSource,
) : HapticRepository {
    override fun isHapticAvailable(): Boolean = dataSource.isAvailable()

    override suspend fun playFeedback(type: HapticFeedbackType): Result<Unit> = try {
        dataSource.playTimings(type)
        Result.success(Unit)
    } catch (ce: CancellationException) {
        throw ce
    } catch (t: Throwable) {
        Result.failure(t)
    }
}
