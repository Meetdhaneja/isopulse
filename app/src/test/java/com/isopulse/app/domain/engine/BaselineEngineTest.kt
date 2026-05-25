package com.isopulse.app.domain.engine

import com.isopulse.app.domain.model.SleepSession
import com.isopulse.app.domain.model.VitalReading
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BaselineEngineTest {
    private val engine = BaselineEngine()

    @Test
    fun requiresFiveDistinctDaysBeforePersonalBaseline() {
        val readings = (1L..4L).map { day -> sampleReading(day) }

        assertNull(engine.calculate(readings))
    }

    @Test
    fun createsPersonalBaselineAfterFiveDays() {
        val readings = (1L..5L).map { day -> sampleReading(day, steps = (6_000 + day * 100).toInt()) }

        val baseline = engine.calculate(readings)

        assertEquals(5, baseline?.daysUsed)
        assertEquals(465.0, baseline?.sleepMinutes ?: 0.0, 0.01)
        assertTrue((baseline?.steps ?: 0.0) > 6_000.0)
    }

    private fun sampleReading(day: Long, steps: Int = 6_200): VitalReading = VitalReading(
        dayEpochDay = day,
        capturedAtMillis = day * 86_400_000,
        restingHeartRateBpm = 61,
        ambientHeartRateBpm = 73,
        spo2Percent = 98.0,
        steps = steps,
        sleepSessions = listOf(
            SleepSession(
                startMillis = 0,
                endMillis = 27_900_000,
                asleepMinutes = 465,
                inBedMinutes = 500
            )
        )
    )
}
