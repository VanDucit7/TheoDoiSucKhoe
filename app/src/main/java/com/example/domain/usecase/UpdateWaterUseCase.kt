package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.repository.HealthRepository

class UpdateWaterUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(currentProgress: DailyProgress, offsetMl: Int) {
        val updatedWater = (currentProgress.waterMl + offsetMl).coerceAtLeast(0)
        repository.insertDailyProgress(currentProgress.copy(waterMl = updatedWater))
    }
}
