package com.isopulse.app.domain.model

data class RecoveryResult(
    val score: Int,
    val state: RecoveryState,
    val metricScores: Map<RecoveryMetric, Double>,
    val usedMetrics: Set<RecoveryMetric>,
    val summary: String
) {
    companion object {
        val NoData = RecoveryResult(
            score = 0,
            state = RecoveryState.NO_DATA,
            metricScores = emptyMap(),
            usedMetrics = emptySet(),
            summary = "Gathering your first local readings."
        )
    }
}

enum class RecoveryState {
    STRONG,
    STABLE,
    SLIGHTLY_LOW,
    NEEDS_REST,
    NO_DATA
}

enum class RecoveryMetric {
    SLEEP,
    RESTING_HEART_RATE,
    AMBIENT_HEART_RATE,
    STEPS,
    SPO2
}
