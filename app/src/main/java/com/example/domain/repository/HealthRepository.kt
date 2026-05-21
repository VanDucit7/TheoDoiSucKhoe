package com.example.domain.repository

import com.example.domain.model.DailyProgress
import com.example.domain.model.HeartRateLog
import kotlinx.coroutines.flow.Flow

interface HealthRepository {
    fun getDailyProgress(date: String): Flow<DailyProgress?>
    fun getAllDailyProgress(): Flow<List<DailyProgress>>
    suspend fun getDailyProgressOneShot(date: String): DailyProgress?
    suspend fun insertDailyProgress(progress: DailyProgress)
    
    fun getAllHeartRateLogs(): Flow<List<HeartRateLog>>
    suspend fun insertHeartRateLog(log: HeartRateLog)
    suspend fun deleteHeartRateLog(id: Int)
    suspend fun clearAllHeartRateLogs()
    
    suspend fun getHealthAdvice(progress: DailyProgress, heartRates: List<HeartRateLog>): String
}
