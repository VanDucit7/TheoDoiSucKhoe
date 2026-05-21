package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow

class GetAllDailyProgressUseCase(private val repository: HealthRepository) {
    operator fun invoke(): Flow<List<DailyProgress>> {
        return repository.getAllDailyProgress()
    }
}
