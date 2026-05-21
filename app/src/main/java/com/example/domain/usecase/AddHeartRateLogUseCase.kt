package com.example.domain.usecase

import com.example.domain.model.HeartRateLog
import com.example.domain.repository.HealthRepository

class AddHeartRateLogUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(bpm: Int, category: String) {
        repository.insertHeartRateLog(
            HeartRateLog(
                bpm = bpm.coerceIn(30, 220),
                category = category
            )
        )
    }
}
