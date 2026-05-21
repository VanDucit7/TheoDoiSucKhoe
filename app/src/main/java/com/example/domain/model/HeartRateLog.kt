package com.example.domain.model

data class HeartRateLog(
    val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val bpm: Int,
    val category: String = "Nghỉ ngơi" // "Nghỉ ngơi", "Vận động", "Bình thường"
)
