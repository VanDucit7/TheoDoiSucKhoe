package com.example.domain.usecase

import com.example.domain.model.HeartRateLog
import com.example.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow

class GetHeartRateLogsUseCase(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<HeartRateLog>> {
        return repository.getAllHeartRateLogs()
    }
}
