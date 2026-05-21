package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.DailyProgress

@Entity(tableName = "daily_progress")
data class DailyProgressEntity(
    @PrimaryKey
    val date: String, // yyyy-MM-dd
    val waterMl: Int = 0,
    val steps: Int = 0,
    val sleepMinutes: Int = 0,
    val weightKg: Double = 0.0
) {
    fun toDomainModel(): DailyProgress {
        return DailyProgress(
            date = date,
            waterMl = waterMl,
            steps = steps,
            sleepMinutes = sleepMinutes,
            weightKg = weightKg
        )
    }

    companion object {
        fun fromDomainModel(domain: DailyProgress): DailyProgressEntity {
            return DailyProgressEntity(
                date = domain.date,
                waterMl = domain.waterMl,
                steps = domain.steps,
                sleepMinutes = domain.sleepMinutes,
                weightKg = domain.weightKg
            )
        }
    }
}
