package com.isopulse.app.domain.engine

import com.isopulse.app.domain.model.PersonalBaseline
import com.isopulse.app.domain.model.VitalReading

class BaselineEngine {
    fun calculate(readings: List<VitalReading>): PersonalBaseline? {
        val dailyReadings = readings
            .groupBy { it.dayEpochDay }
            .mapNotNull { (_, entries) -> entries.maxByOrNull { it.capturedAtMillis } }
            .sortedBy { it.dayEpochDay }

        if (dailyReadings.size < MINIMUM_BASELINE_DAYS) return null

        val sleep = dailyReadings.mapNotNull { it.totalSleepMinutes().takeIf { value -> value > 0 } }
        val restingHr = dailyReadings.mapNotNull { it.restingHeartRateBpm }
        val ambientHr = dailyReadings.mapNotNull { it.ambientHeartRateBpm }
        val steps = dailyReadings.mapNotNull { it.steps }
        val spo2 = dailyReadings.mapNotNull { it.spo2Percent }

        if (sleep.isEmpty() || restingHr.isEmpty() || ambientHr.isEmpty() || steps.isEmpty()) {
            return null
        }

        return PersonalBaseline(
            daysUsed = dailyReadings.size,
            sleepMinutes = sleep.average(),
            restingHeartRateBpm = restingHr.average(),
            ambientHeartRateBpm = ambientHr.average(),
            steps = steps.average(),
            spo2Percent = spo2.takeIf { it.isNotEmpty() }?.average()
        )
    }

    private fun VitalReading.totalSleepMinutes(): Int = sleepSessions.sumOf { it.asleepMinutes }

    companion object {
        const val MINIMUM_BASELINE_DAYS = 5
    }
}
