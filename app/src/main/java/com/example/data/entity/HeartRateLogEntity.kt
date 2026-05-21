package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.HeartRateLog

@Entity(tableName = "heart_rate_logs")
data class HeartRateLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val bpm: Int,
    val category: String = "Nghỉ ngơi"
) {
    fun toDomainModel(): HeartRateLog {
        return HeartRateLog(
            id = id,
            timestamp = timestamp,
            bpm = bpm,
            category = category
        )
    }

    companion object {
        fun fromDomainModel(domain: HeartRateLog): HeartRateLogEntity {
            return HeartRateLogEntity(
                id = domain.id,
                timestamp = domain.timestamp,
                bpm = domain.bpm,
                category = domain.category
            )
        }
    }
}
