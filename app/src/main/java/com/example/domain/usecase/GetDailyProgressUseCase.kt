package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow

class GetDailyProgressUseCase(private val repository: HealthRepository) {
    operator fun invoke(date: String): Flow<DailyProgress?> {
        return repository.getDailyProgress(date)
    }
}
