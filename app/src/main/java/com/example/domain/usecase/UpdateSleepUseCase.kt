package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.repository.HealthRepository

class UpdateSleepUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(currentProgress: DailyProgress, hours: Int, minutes: Int) {
        val totalMinutes = (hours * 60 + minutes).coerceAtLeast(0)
        repository.insertDailyProgress(currentProgress.copy(sleepMinutes = totalMinutes))
    }
}
