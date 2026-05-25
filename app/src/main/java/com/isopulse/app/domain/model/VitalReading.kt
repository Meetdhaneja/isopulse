package com.isopulse.app.domain.model

data class VitalReading(
    val dayEpochDay: Long,
    val capturedAtMillis: Long,
    val heartRateSamples: List<HeartRateSample> = emptyList(),
    val restingHeartRateBpm: Int? = null,
    val ambientHeartRateBpm: Int? = null,
    val spo2Percent: Double? = null,
    val sleepSessions: List<SleepSession> = emptyList(),
    val steps: Int? = null
)

data class HeartRateSample(
    val bpm: Int,
    val timestampMillis: Long
)

data class SleepSession(
    val startMillis: Long,
    val endMillis: Long,
    val asleepMinutes: Int,
    val inBedMinutes: Int
) {
    val efficiency: Double
        get() = if (inBedMinutes > 0) asleepMinutes.toDouble() / inBedMinutes else 0.0
}
