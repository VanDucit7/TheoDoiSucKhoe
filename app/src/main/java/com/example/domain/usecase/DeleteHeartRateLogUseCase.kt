package com.example.domain.usecase

import com.example.domain.repository.HealthRepository

class DeleteHeartRateLogUseCase(private val repository: HealthRepository) {
    suspend operator fun invoke(id: Int) {
        repository.deleteHeartRateLog(id)
    }
}
