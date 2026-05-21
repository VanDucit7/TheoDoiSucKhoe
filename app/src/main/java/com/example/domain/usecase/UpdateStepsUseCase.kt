package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.repository.HealthRepository

class UpdateStepsUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(currentProgress: DailyProgress, offsetSteps: Int) {
        val updatedSteps = (currentProgress.steps + offsetSteps).coerceAtLeast(0)
        repository.insertDailyProgress(currentProgress.copy(steps = updatedSteps))
    }
    
    suspend fun setDirectly(currentProgress: DailyProgress, steps: Int) {
        repository.insertDailyProgress(currentProgress.copy(steps = steps.coerceAtLeast(0)))
    }
}
