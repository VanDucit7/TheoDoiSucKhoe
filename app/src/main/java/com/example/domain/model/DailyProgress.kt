package com.example.domain.model

data class DailyProgress(
    val date: String, // yyyy-MM-dd
    val waterMl: Int = 0,
    val steps: Int = 0,
    val sleepMinutes: Int = 0,
    val weightKg: Double = 0.0
)
