package com.isopulse.app.domain.engine

import com.isopulse.app.domain.model.PersonalBaseline
import com.isopulse.app.domain.model.RecoveryMetric
import com.isopulse.app.domain.model.RecoveryResult
import com.isopulse.app.domain.model.RecoveryState
import com.isopulse.app.domain.model.VitalReading
import kotlin.math.abs
import kotlin.math.roundToInt

class RecoveryEngine {
    fun calculate(reading: VitalReading, baseline: PersonalBaseline? = null): RecoveryResult {
        val scores = buildMap {
            sleepScore(reading, baseline)?.let { put(RecoveryMetric.SLEEP, it) }
            restingHeartRateScore(reading, baseline)?.let { put(RecoveryMetric.RESTING_HEART_RATE, it) }
            ambientHeartRateScore(reading, baseline)?.let { put(RecoveryMetric.AMBIENT_HEART_RATE, it) }
            stepsScore(reading, baseline)?.let { put(RecoveryMetric.STEPS, it) }
            spo2Score(reading)?.let { put(RecoveryMetric.SPO2, it) }
        }

        if (scores.size < MINIMUM_METRICS) return RecoveryResult.NoData

        val activeWeightTotal = scores.keys.sumOf { metricWeights.getValue(it) }
        val normalizedScore = scores.entries.sumOf { (metric, score) ->
            score * (metricWeights.getValue(metric) / activeWeightTotal)
        }.roundToInt().coerceIn(0, 100)

        return RecoveryResult(
            score = normalizedScore,
            state = normalizedScore.toRecoveryState(),
            metricScores = scores,
            usedMetrics = scores.keys,
            summary = summaryFor(normalizedScore)
        )
    }

    private fun sleepScore(reading: VitalReading, baseline: PersonalBaseline?): Double? {
        val totalSleep = reading.sleepSessions.sumOf { it.asleepMinutes }
        if (totalSleep <= 0) return null

        val target = baseline?.sleepMinutes?.coerceAtLeast(360.0) ?: STANDARD_SLEEP_MINUTES
        val durationScore = (totalSleep / target * 100.0).coerceIn(0.0, 100.0)
        val efficiency = reading.sleepSessions.map { it.efficiency }.takeIf { it.isNotEmpty() }?.average() ?: 0.85
        val efficiencyScore = (efficiency / 0.9 * 100.0).coerceIn(0.0, 100.0)
        return (durationScore * 0.75) + (efficiencyScore * 0.25)
    }

    private fun restingHeartRateScore(reading: VitalReading, baseline: PersonalBaseline?): Double? {
        val value = reading.restingHeartRateBpm ?: return null
        val target = baseline?.restingHeartRateBpm ?: STANDARD_RESTING_HR
        return lowerIsBetterScore(value = value.toDouble(), target = target, tolerance = 18.0)
    }

    private fun ambientHeartRateScore(reading: VitalReading, baseline: PersonalBaseline?): Double? {
        val value = reading.ambientHeartRateBpm?.toDouble()
            ?: reading.heartRateSamples.map { it.bpm }.takeIf { it.isNotEmpty() }?.average()
            ?: return null
        val target = baseline?.ambientHeartRateBpm ?: STANDARD_AMBIENT_HR
        return lowerIsBetterScore(value = value, target = target, tolerance = 24.0)
    }

    private fun stepsScore(reading: VitalReading, baseline: PersonalBaseline?): Double? {
        val value = reading.steps ?: return null
        val target = baseline?.steps?.coerceAtLeast(4000.0) ?: STANDARD_STEPS
        val completion = (value / target * 100.0).coerceIn(0.0, 100.0)
        val overload = ((value - target * 1.7) / target * 35.0).coerceAtLeast(0.0)
        return (completion - overload).coerceIn(0.0, 100.0)
    }

    private fun spo2Score(reading: VitalReading): Double? {
        val value = reading.spo2Percent ?: return null
        return when {
            value >= 97.0 -> 100.0
            value >= 95.0 -> 88.0 + ((value - 95.0) * 6.0)
            value >= 92.0 -> 60.0 + ((value - 92.0) * 9.33)
            else -> (value / 92.0 * 60.0).coerceIn(0.0, 60.0)
        }
    }

    private fun lowerIsBetterScore(value: Double, target: Double, tolerance: Double): Double {
        val delta = value - target
        return if (delta <= 0) {
            (100.0 - abs(delta) * 0.6).coerceIn(85.0, 100.0)
        } else {
            (100.0 - (delta / tolerance * 45.0)).coerceIn(0.0, 100.0)
        }
    }

    private fun Int.toRecoveryState(): RecoveryState = when {
        this >= 82 -> RecoveryState.STRONG
        this >= 68 -> RecoveryState.STABLE
        this >= 45 -> RecoveryState.SLIGHTLY_LOW
        else -> RecoveryState.NEEDS_REST
    }

    private fun summaryFor(score: Int): String = when {
        score >= 82 -> "Your body looks ready for a fuller day."
        score >= 68 -> "Your recovery is steady and usable."
        score >= 45 -> "Your signals suggest a gentler pace today."
        else -> "Your local readings suggest prioritizing restoration."
    }

    companion object {
        private const val MINIMUM_METRICS = 2
        private const val STANDARD_SLEEP_MINUTES = 480.0
        private const val STANDARD_RESTING_HR = 62.0
        private const val STANDARD_AMBIENT_HR = 74.0
        private const val STANDARD_STEPS = 8000.0

        private val metricWeights = mapOf(
            RecoveryMetric.SLEEP to 0.30,
            RecoveryMetric.RESTING_HEART_RATE to 0.25,
            RecoveryMetric.AMBIENT_HEART_RATE to 0.20,
            RecoveryMetric.STEPS to 0.15,
            RecoveryMetric.SPO2 to 0.10
        )
    }
}
