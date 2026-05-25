package com.isopulse.app.domain.model

data class PersonalBaseline(
    val daysUsed: Int,
    val sleepMinutes: Double,
    val restingHeartRateBpm: Double,
    val ambientHeartRateBpm: Double,
    val steps: Double,
    val spo2Percent: Double?
)
