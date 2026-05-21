package com.example.data.repository

import com.example.data.dao.HealthDao
import com.example.data.entity.DailyProgressEntity
import com.example.data.entity.HeartRateLogEntity
import com.example.data.remote.HealthAdvisorService
import com.example.domain.model.DailyProgress
import com.example.domain.model.HeartRateLog
import com.example.domain.repository.HealthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HealthRepositoryImpl(
    private val healthDao: HealthDao,
    private val healthAdvisorService: HealthAdvisorService
) : HealthRepository {

    override fun getDailyProgress(date: String): Flow<DailyProgress?> {
        return healthDao.getDailyProgress(date).map { it?.toDomainModel() }
    }

    override fun getAllDailyProgress(): Flow<List<DailyProgress>> {
        return healthDao.getAllDailyProgress().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun getDailyProgressOneShot(date: String): DailyProgress? {
        return healthDao.getDailyProgressOneShot(date)?.toDomainModel()
    }

    override suspend fun insertDailyProgress(progress: DailyProgress) {
        healthDao.insertDailyProgress(DailyProgressEntity.fromDomainModel(progress))
    }

    override fun getAllHeartRateLogs(): Flow<List<HeartRateLog>> {
        return healthDao.getAllHeartRateLogs().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    override suspend fun insertHeartRateLog(log: HeartRateLog) {
        healthDao.insertHeartRateLog(HeartRateLogEntity.fromDomainModel(log))
    }

    override suspend fun deleteHeartRateLog(id: Int) {
        healthDao.deleteHeartRateLog(id)
    }

    override suspend fun clearAllHeartRateLogs() {
        healthDao.clearAllHeartRateLogs()
    }

    override suspend fun getHealthAdvice(progress: DailyProgress, heartRates: List<HeartRateLog>): String {
        return healthAdvisorService.getHealthAdvice(progress, heartRates)
    }
}
