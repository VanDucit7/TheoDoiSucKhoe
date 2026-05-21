package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.repository.HealthRepository

class UpdateWeightUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(currentProgress: DailyProgress, weightKg: Double) {
        repository.insertDailyProgress(currentProgress.copy(weightKg = weightKg.coerceAtLeast(0.0)))
    }
}
