package com.isopulse.app.domain.engine

import com.isopulse.app.domain.model.RecoveryMetric
import com.isopulse.app.domain.model.RecoveryState
import com.isopulse.app.domain.model.SleepSession
import com.isopulse.app.domain.model.VitalReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecoveryEngineTest {
    private val engine = RecoveryEngine()

    @Test
    fun strongRecoveryUsesAllMetricWeights() {
        val result = engine.calculate(
            reading = VitalReading(
                dayEpochDay = 20_000,
                capturedAtMillis = 1_000,
                restingHeartRateBpm = 60,
                ambientHeartRateBpm = 72,
                spo2Percent = 98.0,
                steps = 7_800,
                sleepSessions = listOf(
                    SleepSession(
                        startMillis = 0,
                        endMillis = 27_720_000,
                        asleepMinutes = 462,
                        inBedMinutes = 495
                    )
                )
            )
        )

        assertEquals(RecoveryState.STRONG, result.state)
        assertTrue(result.score in 90..100)
        assertEquals(RecoveryMetric.entries.toSet(), result.usedMetrics)
    }

    @Test
    fun missingSpo2RedistributesWeightAcrossRemainingMetrics() {
        val result = engine.calculate(
            reading = VitalReading(
                dayEpochDay = 20_001,
                capturedAtMillis = 2_000,
                restingHeartRateBpm = 62,
                ambientHeartRateBpm = 74,
                spo2Percent = null,
                steps = 8_000,
                sleepSessions = listOf(
                    SleepSession(
                        startMillis = 0,
                        endMillis = 28_800_000,
                        asleepMinutes = 480,
                        inBedMinutes = 520
                    )
                )
            )
        )

        assertFalse(result.usedMetrics.contains(RecoveryMetric.SPO2))
        assertEquals(4, result.usedMetrics.size)
        assertTrue(result.score >= 95)
    }

    @Test
    fun oneMetricOnlyReturnsNoData() {
        val result = engine.calculate(
            reading = VitalReading(
                dayEpochDay = 20_002,
                capturedAtMillis = 3_000,
                steps = 5_000
            )
        )

        assertEquals(RecoveryState.NO_DATA, result.state)
        assertEquals(0, result.score)
        assertTrue(result.usedMetrics.isEmpty())
    }
}
