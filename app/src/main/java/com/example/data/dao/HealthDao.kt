package com.example.data.dao

import androidx.room.*
import com.example.data.entity.DailyProgressEntity
import com.example.data.entity.HeartRateLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthDao {
    @Query("SELECT * FROM daily_progress ORDER BY date DESC")
    fun getAllDailyProgress(): Flow<List<DailyProgressEntity>>

    @Query("SELECT * FROM daily_progress WHERE date = :date LIMIT 1")
    fun getDailyProgress(date: String): Flow<DailyProgressEntity?>

    @Query("SELECT * FROM daily_progress WHERE date = :date LIMIT 1")
    suspend fun getDailyProgressOneShot(date: String): DailyProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyProgress(progress: DailyProgressEntity)

    @Query("SELECT * FROM heart_rate_logs ORDER BY timestamp DESC")
    fun getAllHeartRateLogs(): Flow<List<HeartRateLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeartRateLog(log: HeartRateLogEntity)

    @Query("DELETE FROM heart_rate_logs WHERE id = :id")
    suspend fun deleteHeartRateLog(id: Int)

    @Query("DELETE FROM heart_rate_logs")
    suspend fun clearAllHeartRateLogs()
}
