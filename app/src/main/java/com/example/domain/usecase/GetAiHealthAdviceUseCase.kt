package com.example.domain.usecase

import com.example.domain.model.DailyProgress
import com.example.domain.model.HeartRateLog
import com.example.domain.repository.HealthRepository

class GetAiHealthAdviceUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(progress: DailyProgress, heartRates: List<HeartRateLog>): String {
        return repository.getHealthAdvice(progress, heartRates)
    }
}
